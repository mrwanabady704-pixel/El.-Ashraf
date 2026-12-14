(function (global) {
  'use strict';

  var ElAshraf = (global.ElAshraf = global.ElAshraf || {});

  var VoiceScriptBuilder = (function () {
    function cleanForSpeech(raw) {
      if (!raw || !String(raw).trim()) return '';
      return String(raw)
        .replace(/•/g, '. ')
        .replace(/—/g, ', ')
        .replace(/\|/g, '. ')
        .split(/\r?\n/)
        .map(function (line) { return line.trim(); })
        .filter(Boolean)
        .map(function (line) {
          if (/[.!؟?۔]$/.test(line)) return line;
          return line + '.';
        })
        .join(' ')
        .replace(/\.\./g, '.')
        .replace(/\s+([.!?،,])/g, '$1')
        .replace(/\s+/g, ' ')
        .trim();
    }

    function splitForTts(text, maxChunkChars) {
      var limit = maxChunkChars || 900;
      var cleaned = (text || '').trim();
      if (!cleaned) return [];
      if (cleaned.length <= limit) return [cleaned];

      var result = [];
      var remaining = cleaned;
      while (remaining.length > limit) {
        var win = remaining.slice(0, limit);
        var candidates = [
          win.lastIndexOf('. '),
          win.lastIndexOf('؟ '),
          win.lastIndexOf('! '),
          win.lastIndexOf('، '),
          win.lastIndexOf(', '),
          win.lastIndexOf(' ')
        ];
        var best = Math.max.apply(null, candidates);
        var breakIdx = best > limit / 3 ? best : limit;
        var piece = remaining.slice(0, Math.min(breakIdx + 1, remaining.length)).trim();
        if (piece) result.push(piece);
        remaining = remaining.slice(Math.min(breakIdx + 1, remaining.length)).trim();
      }
      if (remaining) result.push(remaining);
      return result;
    }

    function buildFullStopSections(stop, stopNumber, totalStops, language) {
      var sections = [];
      var isAr = language === 'ar';
      var title = cleanForSpeech(isAr ? stop.titleAr : stop.titleEn);
      var subtitle = cleanForSpeech(isAr ? stop.subtitleAr : stop.subtitleEn);
      var era = cleanForSpeech(isAr ? stop.eraAr : stop.eraEn);

      var headerParts = [];
      if (isAr) {
        headerParts.push('المحطة رقم ' + stopNumber + ' من ' + totalStops + ': ' + title + '.');
        if (subtitle && subtitle.toLowerCase() !== title.toLowerCase()) headerParts.push(subtitle + '.');
        if (era) headerParts.push('الحقبة التاريخية: ' + era + '.');
      } else {
        headerParts.push('Stop ' + stopNumber + ' of ' + totalStops + ': ' + title + '.');
        if (subtitle && subtitle.toLowerCase() !== title.toLowerCase()) headerParts.push(subtitle + '.');
        if (era) headerParts.push('Historical era: ' + era + '.');
      }
      var headerText = headerParts.join(' ');
      if (headerText.trim()) {
        sections.push({
          sectionKey: 'header',
          labelEn: 'Landmark Overview',
          labelAr: 'تعريف بالمعلم',
          text: headerText
        });
      }

      var narration = cleanForSpeech(isAr ? stop.narrationAr : stop.narrationEn);
      if (narration) {
        sections.push({
          sectionKey: 'narration',
          labelEn: 'Guide Introduction',
          labelAr: 'مقدمة المرشد مروان',
          text: narration
        });
      }

      var description = cleanForSpeech(isAr ? stop.descriptionAr : stop.descriptionEn);
      if (description && description !== narration) {
        splitForTts(description).forEach(function (chunk, idx) {
          sections.push({
            sectionKey: 'dossier_' + idx,
            labelEn: 'History & Architecture',
            labelAr: 'التاريخ والعمارة',
            text: chunk
          });
        });
      }

      return sections;
    }

    return {
      cleanForSpeech: cleanForSpeech,
      splitForTts: splitForTts,
      buildFullStopSections: buildFullStopSections
    };
  })();

  function createOfflineVoiceEngine(options) {
    var onStateChange = options.onStateChange || function () {};
    var customAudioController = options.customAudioController;
    var resolveMediaUrl = options.resolveMediaUrl;

    var synth = global.speechSynthesis || null;
    var androidBridge = global.AndroidOfflineVoice || null;

    var isTtsReady = Boolean(synth || androidBridge);
    var isSpeaking = false;
    var isTourReadingAll = false;
    var activeReadingStopId = null;
    var activeReadingStopIndex = 0;
    var activeSectionLabel = null;
    var playingSourceLabel = null; // 'tts' | 'custom_audio'
    var voiceLanguageOverride = null; // 'ar' | 'en' | null
    var speechRate = 1.0;
    var arOfflineReady = Boolean(androidBridge);
    var enOfflineReady = Boolean(androidBridge);

    var playToken = 0;
    var pendingStopCallback = null;

    function refreshVoiceCapabilities() {
      if (androidBridge) {
        try {
          arOfflineReady = Boolean(androidBridge.isLanguageReady('ar'));
          enOfflineReady = Boolean(androidBridge.isLanguageReady('en'));
        } catch (_) {
          arOfflineReady = true;
          enOfflineReady = true;
        }
        isTtsReady = true;
        emit();
        return;
      }
      if (!synth) {
        isTtsReady = false;
        emit();
        return;
      }
      var voices = synth.getVoices ? synth.getVoices() : [];
      isTtsReady = true;
      var arVoices = voices.filter(function (v) { return (v.lang || '').toLowerCase().indexOf('ar') === 0; });
      var enVoices = voices.filter(function (v) { return (v.lang || '').toLowerCase().indexOf('en') === 0; });
      arOfflineReady = arVoices.some(function (v) { return v.localService; }) || arVoices.length > 0;
      enOfflineReady = enVoices.some(function (v) { return v.localService; }) || enVoices.length > 0;
      emit();
    }

    if (synth && typeof synth.addEventListener === 'function') {
      synth.addEventListener('voiceschanged', refreshVoiceCapabilities);
    }
    refreshVoiceCapabilities();

    function pickBestVoice(lang) {
      if (!synth || !synth.getVoices) return null;
      var voices = synth.getVoices();
      var prefix = lang === 'ar' ? 'ar' : 'en';
      var matching = voices.filter(function (v) {
        return (v.lang || '').toLowerCase().indexOf(prefix) === 0;
      });
      var localPreferred = matching.filter(function (v) { return v.localService; });
      var pool = localPreferred.length ? localPreferred : matching;
      if (!pool.length) return null;

      if (lang === 'ar') {
        return pool.find(function (v) { return v.lang.toLowerCase() === 'ar-eg'; }) ||
               pool.find(function (v) { return v.lang.toLowerCase() === 'ar-sa'; }) ||
               pool[0];
      }
      return pool.find(function (v) { return v.lang.toLowerCase() === 'en-us'; }) ||
             pool.find(function (v) { return v.lang.toLowerCase() === 'en-gb'; }) ||
             pool[0];
    }

    function effectiveLanguage(appLanguage) {
      return voiceLanguageOverride || appLanguage || 'ar';
    }

    function emit() {
      onStateChange(getState());
    }

    function getState() {
      return {
        isTtsSupported: Boolean(synth || androidBridge),
        isTtsReady: isTtsReady,
        isSpeaking: isSpeaking,
        isTourReadingAll: isTourReadingAll,
        activeReadingStopId: activeReadingStopId,
        activeReadingStopIndex: activeReadingStopIndex,
        activeSectionLabel: activeSectionLabel,
        playingSourceLabel: playingSourceLabel,
        voiceLanguageOverride: voiceLanguageOverride,
        speechRate: speechRate,
        arOfflineReady: arOfflineReady,
        enOfflineReady: enOfflineReady
      };
    }

    function stop() {
      playToken += 1;
      if (customAudioController) customAudioController.stop();
      if (synth) {
        try { synth.cancel(); } catch (_) {}
      }
      if (androidBridge) {
        try { androidBridge.stop(); } catch (_) {}
      }
      isSpeaking = false;
      isTourReadingAll = false;
      activeSectionLabel = null;
      playingSourceLabel = null;
      pendingStopCallback = null;
      emit();
    }

    function runQueue(items, token, onFocusStop) {
      if (!items.length || token !== playToken) {
        if (token === playToken) stop();
        return;
      }

      if (androidBridge) {
        var lastBridgeFocusIdx = -1;
        // Android WebView native offline TTS bridge
        global.__elAshrafBridgeUpdate = function (eventToken, eventType, stopId, stopIdx, sectionLabel) {
          if (eventToken !== playToken) return;
          if (eventType === 'start') {
            isSpeaking = true;
            playingSourceLabel = 'tts';
            activeReadingStopId = stopId;
            activeReadingStopIndex = stopIdx;
            activeSectionLabel = sectionLabel;
            if (onFocusStop && lastBridgeFocusIdx !== stopIdx) {
              lastBridgeFocusIdx = stopIdx;
              onFocusStop(stopIdx, true);
            }
            emit();
          } else if (eventType === 'done') {
            isSpeaking = false;
            isTourReadingAll = false;
            activeSectionLabel = null;
            playingSourceLabel = null;
            emit();
          }
        };
        try {
          androidBridge.speakQueue(JSON.stringify({
            token: token,
            language: items[0].lang,
            rate: speechRate,
            items: items
          }));
          isSpeaking = true;
          playingSourceLabel = 'tts';
          activeReadingStopId = items[0].stopId;
          activeReadingStopIndex = items[0].stopIdx;
          activeSectionLabel = items[0].sectionLabel;
          emit();
        } catch (_) {
          stop();
        }
        return;
      }

      if (!synth) {
        stop();
        return;
      }

      try { synth.cancel(); } catch (_) {}
      var cursor = 0;

      function speakNext() {
        if (token !== playToken) return;
        if (cursor >= items.length) {
          isSpeaking = false;
          isTourReadingAll = false;
          activeSectionLabel = null;
          playingSourceLabel = null;
          emit();
          return;
        }
        var item = items[cursor];
        var utt = new global.SpeechSynthesisUtterance(item.text);
        utt.lang = item.lang === 'ar' ? 'ar-EG' : 'en-US';
        var bestVoice = pickBestVoice(item.lang);
        if (bestVoice) utt.voice = bestVoice;
        utt.rate = speechRate;
        utt.pitch = 1.02;

        utt.onstart = function () {
          if (token !== playToken) return;
          isSpeaking = true;
          playingSourceLabel = 'tts';
          activeReadingStopId = item.stopId;
          activeReadingStopIndex = item.stopIdx;
          activeSectionLabel = item.sectionLabel;
          if (item.isFirstOfStop && onFocusStop) {
            onFocusStop(item.stopIdx, true);
          }
          emit();
        };

        utt.onend = function () {
          if (token !== playToken) return;
          cursor += 1;
          speakNext();
        };

        utt.onerror = function () {
          if (token !== playToken) return;
          cursor += 1;
          speakNext();
        };

        // Prime UI state cleanly even before speech engine fires onstart
        isSpeaking = true;
        playingSourceLabel = 'tts';
        activeReadingStopId = item.stopId;
        activeReadingStopIndex = item.stopIdx;
        activeSectionLabel = item.sectionLabel;
        if (item.isFirstOfStop && onFocusStop) {
          onFocusStop(item.stopIdx, true);
        }
        emit();

        synth.speak(utt);
      }

      speakNext();
    }

    function readStopFullInfo(stop, stopIndex, totalStops, language, allStops, onStopFocus) {
      if (!stop) return;
      stop();
      var token = playToken;
      var sections = VoiceScriptBuilder.buildFullStopSections(stop, stopIndex + 1, totalStops, language);
      if (!sections.length) return;
      isTourReadingAll = false;
      var items = sections.map(function (sec, idx) {
        return {
          stopId: stop.id,
          stopIdx: stopIndex,
          sectionLabel: language === 'ar' ? sec.labelAr : sec.labelEn,
          lang: language,
          text: sec.text,
          isFirstOfStop: idx === 0
        };
      });
      pendingStopCallback = onStopFocus || null;
      runQueue(items, token, onStopFocus);
    }

    function readAllStopsTour(stops, startIndex, language, onStopChanged) {
      if (!stops || !stops.length) return;
      stop();
      var token = playToken;
      var safeStart = Math.max(0, Math.min(stops.length - 1, startIndex || 0));
      var items = [];
      for (var i = safeStart; i < stops.length; i++) {
        var s = stops[i];
        var sections = VoiceScriptBuilder.buildFullStopSections(s, i + 1, stops.length, language);
        sections.forEach(function (sec, idx) {
          items.push({
            stopId: s.id,
            stopIdx: i,
            sectionLabel: language === 'ar' ? sec.labelAr : sec.labelEn,
            lang: language,
            text: sec.text,
            isFirstOfStop: idx === 0
          });
        });
      }
      if (!items.length) return;
      isTourReadingAll = true;
      pendingStopCallback = onStopChanged || null;
      runQueue(items, token, onStopChanged);
    }

    function skipStop(stops, delta, language, onStopChanged) {
      if (!stops || !stops.length) return;
      var current = Math.max(0, Math.min(stops.length - 1, activeReadingStopIndex));
      var targetIdx = Math.max(0, Math.min(stops.length - 1, current + delta));
      if (onStopChanged) onStopChanged(targetIdx, true);
      if (isTourReadingAll) {
        readAllStopsTour(stops, targetIdx, language, onStopChanged);
      } else {
        readStopFullInfo(stops[targetIdx], targetIdx, stops.length, language, stops, onStopChanged);
      }
    }

    function playStopNarration(stop, stopMedia, appLanguage) {
      if (!stop) return;
      var lang = effectiveLanguage(appLanguage);
      var matchingAudio = (stopMedia || []).find(function (m) {
        return m.mediaType === 'AUDIO' && m.uri && (m.languageCode === lang || m.languageCode === 'bilingual');
      }) || (stopMedia || []).find(function (m) { return m.mediaType === 'AUDIO' && m.uri; });

      if (matchingAudio && resolveMediaUrl && customAudioController) {
        stop();
        resolveMediaUrl(matchingAudio.uri).then(function (resolved) {
          if (resolved) {
            playingSourceLabel = 'custom_audio';
            activeReadingStopId = stop.id;
            customAudioController.playUrl(matchingAudio.id, resolved);
            return;
          }
          speakQuickNarration(stop, lang);
        });
        return;
      }

      speakQuickNarration(stop, lang);
    }

    function speakQuickNarration(stop, lang) {
      stop();
      var token = playToken;
      var script = VoiceScriptBuilder.cleanForSpeech(
        (lang === 'ar' ? stop.narrationAr : stop.narrationEn) ||
        (lang === 'ar' ? stop.descriptionAr : stop.descriptionEn)
      );
      if (!script) return;
      isTourReadingAll = false;
      runQueue([
        {
          stopId: stop.id,
          stopIdx: Math.max(0, (stop.orderIndex || 1) - 1),
          sectionLabel: lang === 'ar' ? 'مقدمة المرشد مروان' : 'Guide Introduction',
          lang: lang,
          text: script,
          isFirstOfStop: false
        }
      ], token, null);
    }

    function setVoiceLanguage(language, replayStops, onStopChanged) {
      voiceLanguageOverride = language;
      if (isSpeaking && replayStops && replayStops.length) {
        var idx = Math.max(0, Math.min(replayStops.length - 1, activeReadingStopIndex));
        if (isTourReadingAll) {
          readAllStopsTour(replayStops, idx, language, onStopChanged);
        } else {
          readStopFullInfo(replayStops[idx], idx, replayStops.length, language, replayStops, onStopChanged);
        }
      } else {
        emit();
      }
    }

    function setSpeechRate(rate, replayStops, appLanguage, onStopChanged) {
      speechRate = Math.max(0.65, Math.min(1.6, rate));
      if (isSpeaking && replayStops && replayStops.length) {
        var lang = effectiveLanguage(appLanguage);
        var idx = Math.max(0, Math.min(replayStops.length - 1, activeReadingStopIndex));
        if (isTourReadingAll) {
          readAllStopsTour(replayStops, idx, lang, onStopChanged);
        } else {
          readStopFullInfo(replayStops[idx], idx, replayStops.length, lang, replayStops, onStopChanged);
        }
      } else {
        emit();
      }
    }

    return {
      getState: getState,
      effectiveLanguage: effectiveLanguage,
      playStopNarration: playStopNarration,
      readStopFullInfo: readStopFullInfo,
      readAllStopsTour: readAllStopsTour,
      skipStop: skipStop,
      setVoiceLanguage: setVoiceLanguage,
      setSpeechRate: setSpeechRate,
      stop: stop,
      refreshVoiceCapabilities: refreshVoiceCapabilities
    };
  }

  ElAshraf.VoiceScriptBuilder = VoiceScriptBuilder;
  ElAshraf.createOfflineVoiceEngine = createOfflineVoiceEngine;
})(window);
