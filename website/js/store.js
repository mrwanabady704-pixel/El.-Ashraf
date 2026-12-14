(function (global) {
  'use strict';

  var ElAshraf = (global.ElAshraf = global.ElAshraf || {});
  var Data = ElAshraf.Data;

  var STORAGE_KEYS = {
    stops: 'el_ashraf_stops_v1',
    media: 'el_ashraf_media_v1',
    quiz: 'el_ashraf_quiz_v1',
    prefs: 'el_ashraf_prefs_v1',
    quizAnswers: 'el_ashraf_quiz_answers_v1'
  };

  var DEFAULT_PREFS = {
    preferredLanguage: 'ar',
    autoNarrate: false,
    backgroundMusicEnabled: true,
    transitionSfxEnabled: true,
    creatorEditMode: false,
    visitedStopIds: ['stop_01'],
    seedVersion: 0
  };

  // IndexedDB wrapper for binary media files (custom photos, audio, videos, mic recordings)
  var MediaBlobStore = (function () {
    var DB_NAME = 'el_ashraf_tour_media_db';
    var STORE_NAME = 'blobs';
    var urlCache = {};
    var memoryBlobs = {};
    var dbPromise = null;

    function openDb() {
      if (dbPromise) return dbPromise;
      dbPromise = new Promise(function (resolve) {
        if (!global.indexedDB) {
          resolve(null);
          return;
        }
        try {
          var req = global.indexedDB.open(DB_NAME, 1);
          req.onupgradeneeded = function () {
            var db = req.result;
            if (!db.objectStoreNames.contains(STORE_NAME)) {
              db.createObjectStore(STORE_NAME);
            }
          };
          req.onsuccess = function () { resolve(req.result); };
          req.onerror = function () { resolve(null); };
        } catch (e) {
          resolve(null);
        }
      });
      return dbPromise;
    }

    function putBlob(key, blob) {
      memoryBlobs[key] = blob;
      if (urlCache[key]) {
        try { URL.revokeObjectURL(urlCache[key]); } catch (_) {}
      }
      urlCache[key] = URL.createObjectURL(blob);
      return openDb().then(function (db) {
        if (!db) return key;
        return new Promise(function (resolve) {
          try {
            var tx = db.transaction(STORE_NAME, 'readwrite');
            tx.objectStore(STORE_NAME).put(blob, key);
            tx.oncomplete = function () { resolve(key); };
            tx.onerror = function () { resolve(key); };
          } catch (e) {
            resolve(key);
          }
        });
      });
    }

    function getObjectUrl(uri) {
      if (!uri || uri.indexOf('idb://') !== 0) return Promise.resolve(uri || '');
      var key = uri.slice(6);
      if (urlCache[key]) return Promise.resolve(urlCache[key]);
      if (memoryBlobs[key]) {
        urlCache[key] = URL.createObjectURL(memoryBlobs[key]);
        return Promise.resolve(urlCache[key]);
      }
      return openDb().then(function (db) {
        if (!db) return '';
        return new Promise(function (resolve) {
          try {
            var tx = db.transaction(STORE_NAME, 'readonly');
            var req = tx.objectStore(STORE_NAME).get(key);
            req.onsuccess = function () {
              if (req.result) {
                urlCache[key] = URL.createObjectURL(req.result);
                resolve(urlCache[key]);
              } else {
                resolve('');
              }
            };
            req.onerror = function () { resolve(''); };
          } catch (e) {
            resolve('');
          }
        });
      });
    }

    function deleteBlob(uri) {
      if (!uri || uri.indexOf('idb://') !== 0) return Promise.resolve();
      var key = uri.slice(6);
      delete memoryBlobs[key];
      if (urlCache[key]) {
        try { URL.revokeObjectURL(urlCache[key]); } catch (_) {}
        delete urlCache[key];
      }
      return openDb().then(function (db) {
        if (!db) return;
        return new Promise(function (resolve) {
          try {
            var tx = db.transaction(STORE_NAME, 'readwrite');
            tx.objectStore(STORE_NAME).delete(key);
            tx.oncomplete = function () { resolve(); };
            tx.onerror = function () { resolve(); };
          } catch (e) {
            resolve();
          }
        });
      });
    }

    function clearAll() {
      Object.keys(urlCache).forEach(function (k) {
        try { URL.revokeObjectURL(urlCache[k]); } catch (_) {}
      });
      urlCache = {};
      memoryBlobs = {};
      return openDb().then(function (db) {
        if (!db) return;
        return new Promise(function (resolve) {
          try {
            var tx = db.transaction(STORE_NAME, 'readwrite');
            tx.objectStore(STORE_NAME).clear();
            tx.oncomplete = function () { resolve(); };
            tx.onerror = function () { resolve(); };
          } catch (e) {
            resolve();
          }
        });
      });
    }

    function getCachedUrl(uri) {
      if (!uri) return '';
      if (uri.indexOf('idb://') !== 0) return uri;
      return urlCache[uri.slice(6)] || '';
    }

    return {
      saveFile: function (blob) {
        var key = 'blob_' + Date.now() + '_' + Math.random().toString(36).slice(2, 9);
        return putBlob(key, blob).then(function () {
          return 'idb://' + key;
        });
      },
      getObjectUrl: getObjectUrl,
      getCachedUrl: getCachedUrl,
      deleteBlob: deleteBlob,
      clearAll: clearAll
    };
  })();

  function safeReadJson(key, fallback) {
    try {
      var raw = global.localStorage.getItem(key);
      if (!raw) return fallback;
      return JSON.parse(raw);
    } catch (e) {
      return fallback;
    }
  }

  function safeWriteJson(key, value) {
    try {
      global.localStorage.setItem(key, JSON.stringify(value));
    } catch (e) {
      // Ignore quota errors gracefully
    }
  }

  function clamp(num, min, max) {
    return Math.max(min, Math.min(max, num));
  }

  function makeId(prefix) {
    return prefix + '_' + Date.now().toString(36) + '_' + Math.random().toString(36).slice(2, 7);
  }

  function createTourStore() {
    var stops = [];
    var media = [];
    var quizQuestions = [];
    var prefs = Object.assign({}, DEFAULT_PREFS);
    var quizSelectedAnswers = {};
    var listeners = [];

    function notify() {
      var snapshot = getState();
      listeners.forEach(function (fn) {
        try { fn(snapshot); } catch (_) {}
      });
    }

    function persistAll() {
      safeWriteJson(STORAGE_KEYS.stops, stops);
      safeWriteJson(STORAGE_KEYS.media, media);
      safeWriteJson(STORAGE_KEYS.quiz, quizQuestions);
      safeWriteJson(STORAGE_KEYS.prefs, prefs);
      safeWriteJson(STORAGE_KEYS.quizAnswers, quizSelectedAnswers);
    }

    function init() {
      prefs = Object.assign({}, DEFAULT_PREFS, safeReadJson(STORAGE_KEYS.prefs, {}));
      if (!Array.isArray(prefs.visitedStopIds)) prefs.visitedStopIds = ['stop_01'];
      quizSelectedAnswers = safeReadJson(STORAGE_KEYS.quizAnswers, {});
      if (!quizSelectedAnswers || typeof quizSelectedAnswers !== 'object') quizSelectedAnswers = {};

      var storedStops = safeReadJson(STORAGE_KEYS.stops, null);
      var storedMedia = safeReadJson(STORAGE_KEYS.media, null);
      var storedQuiz = safeReadJson(STORAGE_KEYS.quiz, null);

      stops = Array.isArray(storedStops) ? storedStops : [];
      media = Array.isArray(storedMedia) ? storedMedia : [];
      quizQuestions = Array.isArray(storedQuiz) ? storedQuiz : [];

      var defStops = Data.defaultStops();
      var defQuiz = Data.defaultQuizQuestions();

      if (stops.length === 0) {
        stops = defStops;
        quizQuestions = defQuiz;
        prefs.seedVersion = Data.CURRENT_SEED_VERSION;
        persistAll();
      } else if ((prefs.seedVersion || 0) < Data.CURRENT_SEED_VERSION) {
        var existingById = {};
        stops.forEach(function (s) { existingById[s.id] = s; });
        var forceRefreshPhotos = (prefs.seedVersion || 0) < 5;

        var upgradedDefaults = defStops.map(function (def) {
          var existing = existingById[def.id];
          if (forceRefreshPhotos && existing && existing.heroCustomUri) {
            MediaBlobStore.deleteBlob(existing.heroCustomUri);
          }
          var keepCustomHero = !forceRefreshPhotos && existing && existing.heroDrawableKey === def.heroDrawableKey && existing.heroCustomUri;
          return Object.assign({}, def, {
            heroCustomUri: keepCustomHero ? existing.heroCustomUri : '',
            heroHidden: keepCustomHero ? Boolean(existing.heroHidden) : false
          });
        });

        var customStops = stops.filter(function (s) {
          return !defStops.some(function (d) { return d.id === s.id; });
        });
        stops = upgradedDefaults.concat(customStops).sort(function (a, b) {
          return a.orderIndex - b.orderIndex;
        });

        if ((prefs.seedVersion || 0) < 6) {
          quizQuestions = quizQuestions.filter(function (q) {
            return ['quiz_01', 'quiz_02', 'quiz_03', 'quiz_04', 'quiz_05'].indexOf(q.id) === -1;
          });
        }
        var quizMap = {};
        quizQuestions.forEach(function (q) { quizMap[q.id] = q; });
        defQuiz.forEach(function (q) { quizMap[q.id] = q; });
        quizQuestions = Object.keys(quizMap).map(function (k) { return quizMap[k]; })
          .sort(function (a, b) { return a.orderIndex - b.orderIndex; });

        prefs.seedVersion = Data.CURRENT_SEED_VERSION;
        persistAll();
      } else if (quizQuestions.length === 0) {
        quizQuestions = defQuiz;
        prefs.seedVersion = Data.CURRENT_SEED_VERSION;
        persistAll();
      }

      // Warm up IndexedDB object URLs for any custom media/hero blobs
      stops.forEach(function (s) {
        if (s.heroCustomUri && s.heroCustomUri.indexOf('idb://') === 0) {
          MediaBlobStore.getObjectUrl(s.heroCustomUri).then(notify);
        }
      });
      media.forEach(function (m) {
        if (m.uri && m.uri.indexOf('idb://') === 0) {
          MediaBlobStore.getObjectUrl(m.uri).then(notify);
        }
      });
    }

    function getState() {
      return {
        stops: stops.slice().sort(function (a, b) { return a.orderIndex - b.orderIndex; }),
        media: media.slice().sort(function (a, b) { return a.orderIndex - b.orderIndex; }),
        quizQuestions: quizQuestions.slice().sort(function (a, b) { return a.orderIndex - b.orderIndex; }),
        preferences: Object.assign({}, prefs, { visitedStopIds: prefs.visitedStopIds.slice() }),
        quizSelectedAnswers: Object.assign({}, quizSelectedAnswers)
      };
    }

    function subscribe(fn) {
      listeners.push(fn);
      return function () {
        listeners = listeners.filter(function (item) { return item !== fn; });
      };
    }

    function setLanguage(lang) {
      prefs.preferredLanguage = lang === 'en' ? 'en' : 'ar';
      safeWriteJson(STORAGE_KEYS.prefs, prefs);
      notify();
    }

    function toggleLanguage() {
      setLanguage(prefs.preferredLanguage === 'ar' ? 'en' : 'ar');
    }

    function setPref(key, value) {
      prefs[key] = value;
      safeWriteJson(STORAGE_KEYS.prefs, prefs);
      notify();
    }

    function markStopVisited(stopId) {
      if (!stopId) return;
      if (prefs.visitedStopIds.indexOf(stopId) === -1) {
        prefs.visitedStopIds = prefs.visitedStopIds.concat([stopId]);
        safeWriteJson(STORAGE_KEYS.prefs, prefs);
        notify();
      }
    }

    function saveStop(stop, isNew) {
      var titleEn = (stop.titleEn || '').trim();
      var titleAr = (stop.titleAr || '').trim();
      if (!titleEn && !titleAr) {
        throw new Error('Stop title is required.');
      }
      var stopId = (!isNew && stop.id) ? stop.id : makeId('stop');
      var normalized = {
        id: stopId,
        orderIndex: clamp(Number(stop.orderIndex) || 1, 1, 500),
        titleEn: (titleEn || titleAr).slice(0, 120),
        titleAr: (titleAr || titleEn).slice(0, 120),
        subtitleEn: (stop.subtitleEn || '').trim().slice(0, 200),
        subtitleAr: (stop.subtitleAr || '').trim().slice(0, 200),
        eraEn: (stop.eraEn || '').trim().slice(0, 120),
        eraAr: (stop.eraAr || '').trim().slice(0, 120),
        descriptionEn: (stop.descriptionEn || '').trim().slice(0, 12000),
        descriptionAr: (stop.descriptionAr || '').trim().slice(0, 12000),
        narrationEn: (stop.narrationEn || '').trim().slice(0, 6000),
        narrationAr: (stop.narrationAr || '').trim().slice(0, 6000),
        mapX: clamp(Number(stop.mapX) || 0.5, 0.05, 0.95),
        mapY: clamp(Number(stop.mapY) || 0.5, 0.06, 0.94),
        heroDrawableKey: (stop.heroDrawableKey || '').trim().slice(0, 100),
        heroCustomUri: (stop.heroCustomUri || '').trim().slice(0, 2000),
        heroHidden: Boolean(stop.heroHidden),
        updatedAt: Date.now()
      };
      var idx = stops.findIndex(function (s) { return s.id === stopId; });
      if (idx >= 0) stops[idx] = normalized;
      else stops.push(normalized);
      stops.sort(function (a, b) { return a.orderIndex - b.orderIndex; });
      safeWriteJson(STORAGE_KEYS.stops, stops);
      notify();
      return stopId;
    }

    function moveStop(stopId, moveUp) {
      var ordered = stops.slice().sort(function (a, b) { return a.orderIndex - b.orderIndex; });
      var index = ordered.findIndex(function (s) { return s.id === stopId; });
      if (index === -1) return;
      var target = moveUp ? index - 1 : index + 1;
      if (target < 0 || target >= ordered.length) return;
      var temp = ordered[index];
      ordered[index] = ordered[target];
      ordered[target] = temp;
      stops = ordered.map(function (s, i) {
        return Object.assign({}, s, { orderIndex: i + 1 });
      });
      safeWriteJson(STORAGE_KEYS.stops, stops);
      notify();
    }

    function deleteStop(stopId) {
      var target = stops.find(function (s) { return s.id === stopId; });
      if (target && target.heroCustomUri) MediaBlobStore.deleteBlob(target.heroCustomUri);
      media.filter(function (m) { return m.stopId === stopId; }).forEach(function (m) {
        if (m.uri) MediaBlobStore.deleteBlob(m.uri);
      });
      stops = stops.filter(function (s) { return s.id !== stopId; });
      media = media.filter(function (m) { return m.stopId !== stopId; });
      var removedQuizIds = {};
      quizQuestions.forEach(function (q) {
        if (q.stopId === stopId) removedQuizIds[q.id] = true;
      });
      quizQuestions = quizQuestions.filter(function (q) { return q.stopId !== stopId; });
      Object.keys(removedQuizIds).forEach(function (qid) { delete quizSelectedAnswers[qid]; });
      prefs.visitedStopIds = prefs.visitedStopIds.filter(function (id) { return id !== stopId; });
      persistAll();
      notify();
    }

    function restoreDefaultTour() {
      MediaBlobStore.clearAll();
      stops = Data.defaultStops();
      media = [];
      quizQuestions = Data.defaultQuizQuestions();
      quizSelectedAnswers = {};
      prefs.visitedStopIds = ['stop_01'];
      prefs.seedVersion = Data.CURRENT_SEED_VERSION;
      persistAll();
      notify();
    }

    function saveMediaItem(stopId, item, isNew) {
      var id = (!isNew && item.id) ? item.id : makeId('media');
      var normalized = Object.assign({}, item, {
        id: id,
        stopId: stopId,
        createdAt: item.createdAt || Date.now()
      });
      var idx = media.findIndex(function (m) { return m.id === id; });
      if (idx >= 0) media[idx] = normalized;
      else media.push(normalized);
      safeWriteJson(STORAGE_KEYS.media, media);
      notify();
      return id;
    }

    function deleteMediaItem(mediaId) {
      var target = media.find(function (m) { return m.id === mediaId; });
      if (target && target.uri) MediaBlobStore.deleteBlob(target.uri);
      media = media.filter(function (m) { return m.id !== mediaId; });
      safeWriteJson(STORAGE_KEYS.media, media);
      notify();
    }

    function saveQuizQuestion(question, isNew) {
      var qEn = (question.questionEn || '').trim();
      var qAr = (question.questionAr || '').trim();
      if (!qEn && !qAr) throw new Error('Question text is required.');
      var optsEn = (question.optionsEn || []).map(function (o) { return (o || '').trim(); }).filter(Boolean);
      var optsAr = (question.optionsAr || []).map(function (o) { return (o || '').trim(); }).filter(Boolean);
      var finalOptsEn = optsEn.length ? optsEn : optsAr;
      var finalOptsAr = optsAr.length ? optsAr : optsEn;
      var maxLen = Math.min(finalOptsEn.length, finalOptsAr.length);
      if (maxLen < 2) throw new Error('At least 2 answer options are required.');

      var id = (!isNew && question.id) ? question.id : makeId('quiz');
      var normalized = {
        id: id,
        stopId: (question.stopId || '').trim(),
        orderIndex: Number(question.orderIndex) || quizQuestions.length + 1,
        questionEn: qEn || qAr,
        questionAr: qAr || qEn,
        optionsEn: finalOptsEn.slice(0, maxLen),
        optionsAr: finalOptsAr.slice(0, maxLen),
        correctIndex: clamp(Number(question.correctIndex) || 0, 0, maxLen - 1),
        explanationEn: (question.explanationEn || '').trim(),
        explanationAr: (question.explanationAr || '').trim()
      };
      var idx = quizQuestions.findIndex(function (q) { return q.id === id; });
      if (idx >= 0) quizQuestions[idx] = normalized;
      else quizQuestions.push(normalized);
      safeWriteJson(STORAGE_KEYS.quiz, quizQuestions);
      notify();
      return id;
    }

    function deleteQuizQuestion(questionId) {
      quizQuestions = quizQuestions.filter(function (q) { return q.id !== questionId; });
      delete quizSelectedAnswers[questionId];
      safeWriteJson(STORAGE_KEYS.quiz, quizQuestions);
      safeWriteJson(STORAGE_KEYS.quizAnswers, quizSelectedAnswers);
      notify();
    }

    function recordQuizAnswer(questionId, optionIndex) {
      if (!questionId || Object.prototype.hasOwnProperty.call(quizSelectedAnswers, questionId)) return;
      quizSelectedAnswers[questionId] = optionIndex;
      safeWriteJson(STORAGE_KEYS.quizAnswers, quizSelectedAnswers);
      notify();
    }

    function resetQuizAnswers(questionIdsOrNull) {
      if (!questionIdsOrNull) {
        quizSelectedAnswers = {};
      } else {
        questionIdsOrNull.forEach(function (id) { delete quizSelectedAnswers[id]; });
      }
      safeWriteJson(STORAGE_KEYS.quizAnswers, quizSelectedAnswers);
      notify();
    }

    function exportLanguagePackJson() {
      var sorted = stops.slice().sort(function (a, b) { return a.orderIndex - b.orderIndex; });
      var payload = {
        tourName: 'El Ashraf Street - خط سير شارع الأشراف',
        version: 1,
        stops: sorted.map(function (s) {
          return {
            id: s.id,
            orderIndex: s.orderIndex,
            titleEn: s.titleEn,
            titleAr: s.titleAr,
            subtitleEn: s.subtitleEn,
            subtitleAr: s.subtitleAr,
            eraEn: s.eraEn,
            eraAr: s.eraAr,
            descriptionEn: s.descriptionEn,
            descriptionAr: s.descriptionAr,
            narrationEn: s.narrationEn,
            narrationAr: s.narrationAr,
            mapX: s.mapX,
            mapY: s.mapY,
            heroDrawableKey: s.heroDrawableKey
          };
        })
      };
      return JSON.stringify(payload, null, 2);
    }

    function importLanguagePackJson(rawJson) {
      var parsed = JSON.parse((rawJson || '').trim());
      var array = Array.isArray(parsed) ? parsed : (parsed && Array.isArray(parsed.stops) ? parsed.stops : null);
      if (!array) throw new Error("JSON must contain a 'stops' array.");

      var byId = {};
      var byOrder = {};
      stops.forEach(function (s) {
        byId[s.id] = s;
        byOrder[s.orderIndex] = s;
      });

      var importedCount = 0;
      array.forEach(function (item, idx) {
        if (!item || typeof item !== 'object') return;
        var idRaw = (item.id || '').trim();
        var order = clamp(Number(item.orderIndex) || (idx + 1), 1, 500);
        var base = byId[idRaw] || byOrder[order];
        var id = idRaw || (base ? base.id : makeId('stop'));
        var titleEn = (item.titleEn !== undefined ? String(item.titleEn) : (base ? base.titleEn : '')).trim().slice(0, 120);
        var titleAr = (item.titleAr !== undefined ? String(item.titleAr) : (base ? base.titleAr : '')).trim().slice(0, 120);
        if (!titleEn && !titleAr) return;

        var merged = {
          id: id,
          orderIndex: order,
          titleEn: titleEn || titleAr,
          titleAr: titleAr || titleEn,
          subtitleEn: (item.subtitleEn !== undefined ? String(item.subtitleEn) : (base ? base.subtitleEn : '')).trim().slice(0, 200),
          subtitleAr: (item.subtitleAr !== undefined ? String(item.subtitleAr) : (base ? base.subtitleAr : '')).trim().slice(0, 200),
          eraEn: (item.eraEn !== undefined ? String(item.eraEn) : (base ? base.eraEn : '')).trim().slice(0, 120),
          eraAr: (item.eraAr !== undefined ? String(item.eraAr) : (base ? base.eraAr : '')).trim().slice(0, 120),
          descriptionEn: (item.descriptionEn !== undefined ? String(item.descriptionEn) : (base ? base.descriptionEn : '')).trim().slice(0, 12000),
          descriptionAr: (item.descriptionAr !== undefined ? String(item.descriptionAr) : (base ? base.descriptionAr : '')).trim().slice(0, 12000),
          narrationEn: (item.narrationEn !== undefined ? String(item.narrationEn) : (base ? base.narrationEn : '')).trim().slice(0, 6000),
          narrationAr: (item.narrationAr !== undefined ? String(item.narrationAr) : (base ? base.narrationAr : '')).trim().slice(0, 6000),
          mapX: item.mapX !== undefined ? clamp(Number(item.mapX) || 0.5, 0.05, 0.95) : (base ? base.mapX : 0.5),
          mapY: item.mapY !== undefined ? clamp(Number(item.mapY) || 0.5, 0.06, 0.94) : (base ? base.mapY : 0.5),
          heroDrawableKey: (item.heroDrawableKey !== undefined ? String(item.heroDrawableKey) : (base ? base.heroDrawableKey : '')).trim().slice(0, 100),
          heroCustomUri: base ? base.heroCustomUri : '',
          heroHidden: base ? Boolean(base.heroHidden) : false,
          updatedAt: Date.now()
        };

        var pos = stops.findIndex(function (s) { return s.id === id; });
        if (pos >= 0) stops[pos] = merged;
        else stops.push(merged);
        importedCount += 1;
      });

      stops.sort(function (a, b) { return a.orderIndex - b.orderIndex; });
      safeWriteJson(STORAGE_KEYS.stops, stops);
      notify();
      return importedCount;
    }

    init();

    return {
      getState: getState,
      subscribe: subscribe,
      setLanguage: setLanguage,
      toggleLanguage: toggleLanguage,
      setPref: setPref,
      markStopVisited: markStopVisited,
      saveStop: saveStop,
      moveStop: moveStop,
      deleteStop: deleteStop,
      restoreDefaultTour: restoreDefaultTour,
      saveMediaItem: saveMediaItem,
      deleteMediaItem: deleteMediaItem,
      saveQuizQuestion: saveQuizQuestion,
      deleteQuizQuestion: deleteQuizQuestion,
      recordQuizAnswer: recordQuizAnswer,
      resetQuizAnswers: resetQuizAnswers,
      exportLanguagePackJson: exportLanguagePackJson,
      importLanguagePackJson: importLanguagePackJson
    };
  }

  ElAshraf.MediaBlobStore = MediaBlobStore;
  ElAshraf.createTourStore = createTourStore;
})(window);
