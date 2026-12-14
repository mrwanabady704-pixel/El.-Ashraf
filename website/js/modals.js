(function (global) {
  'use strict';

  var ElAshraf = (global.ElAshraf = global.ElAshraf || {});
  var Data = ElAshraf.Data;
  var MediaBlobStore = ElAshraf.MediaBlobStore;

  function esc(str) {
    return String(str || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  function renderDossierHtml(text, compactPreview) {
    var lines = String(text || '')
      .split(/\r?\n/)
      .map(function (l) { return l.trim(); })
      .filter(Boolean);
    var visible = compactPreview ? lines.slice(0, 4) : lines;
    if (!visible.length) return '';

    return visible.map(function (line) {
      var isMajor =
        line.indexOf('أولاً:') === 0 ||
        line.indexOf('ثانياً:') === 0 ||
        line.indexOf('ثالثاً:') === 0 ||
        line.indexOf('البناء والتاريخ:') === 0 ||
        line.indexOf('I.') === 0 ||
        line.indexOf('II.') === 0 ||
        line.indexOf('III.') === 0 ||
        line.indexOf('Building & History:') === 0 ||
        line.indexOf('ملحوظة:') === 0 ||
        line.indexOf('Note:') === 0;

      var isSub =
        /^(\d+|\d+\.)\s+.+/.test(line) ||
        line.indexOf('أهم العناصر') === 0 ||
        line.indexOf('أولًا:') === 0 ||
        line.indexOf('ثانيًا:') === 0 ||
        line.indexOf('Key Architectural Elements') === 0;

      if (isMajor) return '<div class="dossier-major">' + esc(line) + '</div>';
      if (isSub && !compactPreview) return '<div class="dossier-sub">' + esc(line) + '</div>';
      return '<div class="' + (compactPreview ? 'dossier-preview' : 'dossier-text') + '">' + esc(line) + '</div>';
    }).join('');
  }

  function resolveUrlSync(uri) {
    if (!uri) return '';
    if (uri.indexOf('idb://') === 0) return MediaBlobStore.getCachedUrl(uri);
    return uri;
  }

  function renderQuizCardHtml(q, displayNumber, selectedIdx, language, creatorEditMode) {
    var isAr = language === 'ar';
    var opts = isAr ? q.optionsAr : q.optionsEn;
    var qText = isAr ? q.questionAr : q.questionEn;
    var expl = isAr ? q.explanationAr : q.explanationEn;
    var answered = selectedIdx !== undefined && selectedIdx !== null;
    var isCorrect = answered && selectedIdx === q.correctIndex;

    var optionsHtml = (opts || []).map(function (opt, i) {
      var cls = 'quiz-option-btn';
      var icon = '';
      if (answered) {
        if (i === q.correctIndex) {
          cls += ' correct';
          icon = '<span>✓</span>';
        } else if (i === selectedIdx) {
          cls += ' wrong';
          icon = '<span>✕</span>';
        }
      }
      return (
        '<button type="button" class="' + cls + '" data-quiz-answer="' + esc(q.id) + '" data-opt-idx="' + i + '" ' +
        (answered ? 'disabled' : '') + '>' +
        '<span>' + esc(opt) + '</span>' + icon +
        '</button>'
      );
    }).join('');

    var editActions = creatorEditMode
      ? '<div class="row-gap">' +
        '<button type="button" class="glass-circle sm" data-quiz-edit="' + esc(q.id) + '" title="Edit question">✎</button>' +
        '<button type="button" class="glass-circle sm" style="color:var(--rose-error)" data-quiz-delete="' + esc(q.id) + '" title="Delete question">🗑</button>' +
        '</div>'
      : '';

    var explanationHtml = answered
      ? '<div class="quiz-explanation ' + (isCorrect ? 'correct' : 'wrong') + '">' +
        '<strong>' + (isCorrect ? (isAr ? 'إجابة صحيحة! ' : 'Correct! ') : (isAr ? 'إجابة غير صحيحة. ' : 'Not quite. ')) + '</strong>' +
        esc(expl) +
        '</div>'
      : '';

    return (
      '<div class="liquid-glass" style="padding:14px;border-radius:20px;display:flex;flex-direction:column;gap:8px;">' +
      '  <div class="row-between">' +
      '    <div style="font-size:12px;font-weight:800;color:var(--cairo-gold);">' +
      (isAr ? 'سؤال ' + displayNumber : 'Question ' + displayNumber) +
      '    </div>' + editActions +
      '  </div>' +
      '  <div style="font-size:15px;font-weight:700;color:var(--limestone-cream);">' + esc(qText) + '</div>' +
      '  <div style="display:flex;flex-direction:column;gap:6px;">' + optionsHtml + '</div>' +
      explanationHtml +
      '</div>'
    );
  }

  function createModalsController(ctx) {
    var modalRoot = ctx.modalRoot;
    var store = ctx.store;
    var voiceEngine = ctx.voiceEngine;
    var audioController = ctx.audioController;
    var atmosphere = ctx.atmosphere;
    var showToast = ctx.showToast;
    var getActiveIndex = ctx.getActiveIndex;
    var jumpToStopIndex = ctx.jumpToStopIndex;

    var activeModal = null; // { type, stopId, tab, stopFilterId, quizEditTarget, stopEditorId, mediaEditTarget }
    var searchQuery = '';
    var mediaRecorder = null;
    var recordedChunks = [];
    var isRecordingMic = false;

    function close() {
      if (isRecordingMic && mediaRecorder) {
        try { mediaRecorder.stop(); } catch (_) {}
      }
      isRecordingMic = false;
      activeModal = null;
      modalRoot.innerHTML = '';
    }

    function openStopDetail(stopId) {
      activeModal = { type: 'stop_detail', stopId: stopId };
      render();
    }

    function openPassportQuiz(tab, filterStopId) {
      activeModal = {
        type: 'passport_quiz',
        tab: tab || 0,
        stopFilterId: filterStopId || null
      };
      render();
    }

    function openSearchTimeline() {
      searchQuery = '';
      activeModal = { type: 'search_timeline' };
      render();
    }

    function openVoiceAssistant() {
      activeModal = { type: 'voice_assistant' };
      render();
    }

    function openStopEditor(stopId) {
      activeModal = { type: 'stop_editor', stopId: stopId || null };
      render();
    }

    function render() {
      if (!activeModal) {
        modalRoot.innerHTML = '';
        return;
      }
      var state = store.getState();
      var lang = state.preferences.preferredLanguage;
      var dir = lang === 'ar' ? 'rtl' : 'ltr';

      if (activeModal.type === 'voice_assistant') {
        renderVoiceAssistantModal(state, lang, dir);
      } else if (activeModal.type === 'passport_quiz') {
        renderPassportQuizModal(state, lang, dir);
      } else if (activeModal.type === 'search_timeline') {
        renderSearchModal(state, lang, dir);
      } else if (activeModal.type === 'stop_detail') {
        renderStopDetailModal(state, lang, dir);
      } else if (activeModal.type === 'stop_editor') {
        renderStopEditorModal(state, lang, dir);
      } else if (activeModal.type === 'quiz_editor') {
        renderQuizEditorModal(state, lang, dir);
      } else if (activeModal.type === 'media_editor') {
        renderMediaEditorModal(state, lang, dir);
      }
    }

    function bindBackdropClose(sheetContainer) {
      var backdrop = sheetContainer.querySelector('.modal-backdrop');
      if (backdrop) {
        backdrop.addEventListener('click', function (ev) {
          if (ev.target === backdrop) close();
        });
      }
      sheetContainer.querySelectorAll('[data-close-modal]').forEach(function (btn) {
        btn.addEventListener('click', close);
      });
    }

    function renderVoiceAssistantModal(state, appLang, dir) {
      var stops = state.stops;
      var vState = voiceEngine.getState();
      var voiceLang = voiceEngine.effectiveLanguage(appLang);
      var isArUi = appLang === 'ar';
      var focusIdx = vState.isSpeaking
        ? Math.max(0, Math.min(stops.length - 1, vState.activeReadingStopIndex))
        : Math.max(0, Math.min(stops.length - 1, getActiveIndex()));
      var focusedStop = stops[focusIdx] || null;
      var readyForLang = voiceLang === 'ar' ? vState.arOfflineReady : vState.enOfflineReady;

      var statusText = !vState.isTtsSupported
        ? (isArUi ? 'متصفح هذا الجهاز لا يدعم النطق الصوتي المدمج' : 'Browser speech synthesis unavailable on this device')
        : (readyForLang
          ? (isArUi ? 'يعمل بدون إنترنت • قراءة شاملة لكل المعلومات' : '100% Offline • Reads full dossier, history & intro')
          : (isArUi ? 'يستخدم صوت النظام المثبت (تحقق من حزمة اللغة)' : 'Uses installed system voice (check OS language packs)'));

      var nowPlayingHtml = focusedStop
        ? '<div class="liquid-glass ' + (vState.isSpeaking ? 'highlighted' : '') + '" style="padding:14px;border-radius:22px;display:flex;flex-direction:column;gap:10px;">' +
          '  <div class="row-gap">' +
          '    <div style="width:40px;height:40px;border-radius:50%;display:flex;align-items:center;justify-content:center;background:' + (vState.isSpeaking ? 'var(--marwan-neon)' : 'var(--cairo-gold)') + ';color:var(--emerald-night);font-size:18px;font-weight:900;">🔊</div>' +
          '    <div style="flex:1;min-width:0;">' +
          '      <div style="font-size:15px;font-weight:800;color:var(--cairo-gold);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' +
          focusedStop.orderIndex + ' / ' + stops.length + ' • ' + esc(voiceLang === 'ar' ? focusedStop.titleAr : focusedStop.titleEn) +
          '      </div>' +
          '      <div style="font-size:12px;color:' + (vState.isSpeaking ? 'var(--marwan-neon)' : 'var(--muted-sage)') + ';">' +
          esc(vState.isSpeaking && vState.activeSectionLabel
            ? vState.activeSectionLabel + ' (' + (voiceLang === 'ar' ? 'بالعربية' : 'English') + ')'
            : ((voiceLang === 'ar' ? focusedStop.eraAr : focusedStop.eraEn) || '')) +
          '      </div>' +
          '    </div>' +
          '  </div>' +
          '  <div class="row-gap">' +
          '    <button type="button" class="glass-circle lg" id="va-prev-btn" aria-label="Previous stop">⏮</button>' +
          '    <button type="button" class="glass-pill ' + (vState.isSpeaking && !vState.isTourReadingAll ? 'active-neon' : 'active-gold') + '" style="flex:1;" id="va-read-stop-btn">' +
          (vState.isSpeaking && !vState.isTourReadingAll
            ? (isArUi ? '⏹ إيقاف' : '⏹ Stop')
            : (isArUi ? '🗣 اقرأ المحطة' : '🗣 Read Stop')) +
          '    </button>' +
          '    <button type="button" class="glass-pill ' + (vState.isSpeaking && vState.isTourReadingAll ? 'active-neon' : '') + '" style="flex:1;color:' + (vState.isSpeaking && vState.isTourReadingAll ? 'var(--emerald-night)' : 'var(--marwan-neon)') + ';" id="va-read-all-btn">' +
          (vState.isSpeaking && vState.isTourReadingAll
            ? (isArUi ? '⏹ إيقاف الكل' : '⏹ Stop Tour')
            : (isArUi ? '📜 اقرأ الـ ١٠' : '📜 Read All 10')) +
          '    </button>' +
          '    <button type="button" class="glass-circle lg" id="va-next-btn" aria-label="Next stop">⏭</button>' +
          '  </div>' +
          '</div>'
        : '';

      var listHtml = stops.map(function (s, idx) {
        var speakingThis = vState.isSpeaking && vState.activeReadingStopId === s.id;
        return (
          '<div class="liquid-glass ' + (speakingThis ? 'highlighted' : '') + '" data-va-stop-idx="' + idx + '" style="padding:10px 12px;border-radius:18px;display:flex;align-items:center;gap:10px;cursor:pointer;">' +
          '  <div style="width:34px;height:34px;border-radius:50%;display:flex;align-items:center;justify-content:center;font-weight:800;background:' + (speakingThis ? 'var(--marwan-neon)' : 'rgba(20,73,63,0.85)') + ';color:' + (speakingThis ? 'var(--emerald-night)' : 'var(--cairo-gold)') + ';">' + s.orderIndex + '</div>' +
          '  <div style="flex:1;min-width:0;">' +
          '    <div style="font-size:14px;font-weight:700;color:var(--limestone-cream);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(voiceLang === 'ar' ? s.titleAr : s.titleEn) + '</div>' +
          '    <div style="font-size:12px;color:' + (speakingThis ? 'var(--marwan-neon)' : 'var(--muted-sage)') + ';white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(speakingThis && vState.activeSectionLabel ? vState.activeSectionLabel : (voiceLang === 'ar' ? s.eraAr : s.eraEn)) + '</div>' +
          '  </div>' +
          '  <button type="button" class="glass-circle ' + (speakingThis ? 'active-neon' : '') + '" aria-label="Play stop">' + (speakingThis ? '⏹' : '▶') + '</button>' +
          '</div>'
        );
      }).join('');

      modalRoot.innerHTML =
        '<div class="modal-backdrop" dir="' + dir + '">' +
        '  <div class="modal-sheet">' +
        '    <div class="modal-header">' +
        '      <div class="row-gap" style="flex:1;min-width:0;">' +
        ElAshraf.Map.marwanAvatarSvg(44, vState.isSpeaking) +
        '        <div>' +
        '          <div style="font-size:18px;font-weight:800;color:var(--cairo-gold);">' + (isArUi ? 'المساعد الصوتي المدمج' : 'Offline Voice Assistant') + '</div>' +
        '          <div style="font-size:12px;color:' + (readyForLang ? 'var(--marwan-neon)' : 'var(--cairo-gold)') + ';">' + esc(statusText) + '</div>' +
        '        </div>' +
        '      </div>' +
        '      <button type="button" class="glass-circle sm" data-close-modal aria-label="Close">✕</button>' +
        '    </div>' +
        '    <div class="modal-body">' +
        '      <div class="row-between" style="flex-wrap:wrap;">' +
        '        <div class="row-gap">' +
        '          <button type="button" class="glass-pill ' + (voiceLang === 'ar' ? 'active-neon' : '') + '" data-va-lang="ar">العربية</button>' +
        '          <button type="button" class="glass-pill ' + (voiceLang === 'en' ? 'active-gold' : '') + '" data-va-lang="en">English</button>' +
        '        </div>' +
        '        <div class="row-gap">' +
        '          <span style="color:var(--cairo-gold);font-size:13px;">⏱</span>' +
        [0.85, 1.0, 1.2].map(function (rate) {
          var act = Math.abs(vState.speechRate - rate) < 0.05;
          return '<button type="button" class="glass-pill ' + (act ? 'active-gold' : '') + '" data-va-rate="' + rate + '">' + rate + 'x</button>';
        }).join('') +
        '        </div>' +
        '      </div>' +
        nowPlayingHtml +
        '      <div style="font-size:14px;font-weight:800;color:var(--cairo-gold);">' + (isArUi ? 'قائمة المعالم الصوتية (' + stops.length + ')' : 'All Locations Audio Guide (' + stops.length + ')') + '</div>' +
        '      <div style="display:flex;flex-direction:column;gap:8px;">' + listHtml + '</div>' +
        '    </div>' +
        '  </div>' +
        '</div>';

      bindBackdropClose(modalRoot);

      modalRoot.querySelectorAll('[data-va-lang]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          atmosphere.unlock();
          voiceEngine.setVoiceLanguage(btn.getAttribute('data-va-lang'), stops, jumpToStopIndex);
        });
      });

      modalRoot.querySelectorAll('[data-va-rate]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          atmosphere.unlock();
          voiceEngine.setSpeechRate(parseFloat(btn.getAttribute('data-va-rate')), stops, voiceLang, jumpToStopIndex);
        });
      });

      var prevBtn = modalRoot.querySelector('#va-prev-btn');
      var nextBtn = modalRoot.querySelector('#va-next-btn');
      var readStopBtn = modalRoot.querySelector('#va-read-stop-btn');
      var readAllBtn = modalRoot.querySelector('#va-read-all-btn');

      if (prevBtn) prevBtn.addEventListener('click', function () {
        atmosphere.unlock();
        voiceEngine.skipStop(stops, -1, voiceLang, jumpToStopIndex);
      });
      if (nextBtn) nextBtn.addEventListener('click', function () {
        atmosphere.unlock();
        voiceEngine.skipStop(stops, +1, voiceLang, jumpToStopIndex);
      });
      if (readStopBtn && focusedStop) readStopBtn.addEventListener('click', function () {
        atmosphere.unlock();
        if (vState.isSpeaking && !vState.isTourReadingAll) voiceEngine.stop();
        else voiceEngine.readStopFullInfo(focusedStop, focusIdx, stops.length, voiceLang, stops, jumpToStopIndex);
      });
      if (readAllBtn) readAllBtn.addEventListener('click', function () {
        atmosphere.unlock();
        if (vState.isSpeaking && vState.isTourReadingAll) voiceEngine.stop();
        else voiceEngine.readAllStopsTour(stops, focusIdx, voiceLang, jumpToStopIndex);
      });

      modalRoot.querySelectorAll('[data-va-stop-idx]').forEach(function (card) {
        card.addEventListener('click', function () {
          atmosphere.unlock();
          var idx = parseInt(card.getAttribute('data-va-stop-idx'), 10);
          var s = stops[idx];
          if (!s) return;
          jumpToStopIndex(idx);
          if (vState.isSpeaking && vState.activeReadingStopId === s.id) {
            voiceEngine.stop();
          } else {
            voiceEngine.readStopFullInfo(s, idx, stops.length, voiceLang, stops, jumpToStopIndex);
          }
        });
      });
    }

    function renderPassportQuizModal(state, lang, dir) {
      var isAr = lang === 'ar';
      var stops = state.stops;
      var visitedSet = {};
      state.preferences.visitedStopIds.forEach(function (id) { visitedSet[id] = true; });
      var tab = activeModal.tab || 0;
      var stopsById = {};
      stops.forEach(function (s) { stopsById[s.id] = s; });

      var bodyHtml = '';
      if (tab === 0) {
        var visitedCount = stops.filter(function (s) { return visitedSet[s.id]; }).length;
        var pct = stops.length ? Math.round((visitedCount / stops.length) * 100) : 0;
        var rank = stops.length && visitedCount >= stops.length
          ? (isAr ? 'حارس شارع الأشراف' : 'Master of El Ashraf Street')
          : (visitedCount >= 7 ? (isAr ? 'مؤرخ القباب' : 'Dome Historian')
            : (visitedCount >= 3 ? (isAr ? 'رحالة الأشراف' : 'Al-Ashraf Traveler')
              : (isAr ? 'زائر جديد' : 'Street Explorer')));

        var stampsHtml = stops.map(function (s, idx) {
          var v = Boolean(visitedSet[s.id]);
          return (
            '<div class="liquid-glass stamp-card ' + (v ? 'highlighted' : '') + '" data-jump-stop="' + idx + '">' +
            '  <div style="width:30px;height:30px;border-radius:50%;display:flex;align-items:center;justify-content:center;font-weight:800;background:' + (v ? 'var(--marwan-neon)' : 'rgba(255,255,255,0.12)') + ';color:' + (v ? 'var(--emerald-night)' : '#fff') + ';">' + s.orderIndex + '</div>' +
            '  <div style="flex:1;min-width:0;">' +
            '    <div style="font-size:13px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(isAr ? s.titleAr : s.titleEn) + '</div>' +
            '    <div style="font-size:11px;color:' + (v ? 'var(--marwan-neon)' : 'var(--muted-sage)') + ';">' + (v ? (isAr ? 'تمت الزيارة ✓' : 'Visited ✓') : (isAr ? 'اضغط للانتقال' : 'Tap to visit')) + '</div>' +
            '  </div>' +
            '</div>'
          );
        }).join('');

        bodyHtml =
          '<div class="liquid-glass highlighted" style="padding:14px;display:flex;flex-direction:column;gap:10px;">' +
          '  <div class="row-gap">' +
          ElAshraf.Map.marwanAvatarSvg(48, false) +
          '    <div>' +
          '      <div style="font-size:12px;color:var(--cairo-gold);font-weight:700;">' + (isAr ? 'الرتبة الحالية' : 'Explorer Rank') + '</div>' +
          '      <div style="font-size:18px;font-weight:800;color:var(--marwan-neon);">' + esc(rank) + '</div>' +
          '    </div>' +
          '  </div>' +
          '  <div class="progress-track"><div class="progress-fill" style="width:' + pct + '%;"></div></div>' +
          '  <div style="font-size:13px;font-weight:700;">' + (isAr ? 'اكتشفت ' + visitedCount + ' من ' + stops.length + ' معالم' : 'Visited ' + visitedCount + ' of ' + stops.length + ' landmarks') + '</div>' +
          '</div>' +
          '<div class="stamp-grid">' + stampsHtml + '</div>';
      } else {
        var filterId = activeModal.stopFilterId;
        var filteredQs = filterId
          ? state.quizQuestions.filter(function (q) { return q.stopId === filterId; })
          : state.quizQuestions;
        var answeredCount = filteredQs.filter(function (q) {
          return Object.prototype.hasOwnProperty.call(state.quizSelectedAnswers, q.id);
        }).length;
        var correctCount = filteredQs.filter(function (q) {
          return state.quizSelectedAnswers[q.id] === q.correctIndex;
        }).length;

        var filterPills =
          '<button type="button" class="glass-pill ' + (!filterId ? 'active-neon' : '') + '" data-quiz-filter="">' +
          (isAr ? 'الكل (' + state.quizQuestions.length + ')' : 'All Stops (' + state.quizQuestions.length + ')') +
          '</button>' +
          stops.map(function (s) {
            var countForStop = state.quizQuestions.filter(function (q) { return q.stopId === s.id; }).length;
            var active = filterId === s.id;
            return (
              '<button type="button" class="glass-pill ' + (active ? 'active-gold' : '') + '" data-quiz-filter="' + esc(s.id) + '">' +
              s.orderIndex + '. ' + esc(isAr ? s.titleAr : s.titleEn) + ' (' + countForStop + ')' +
              '</button>'
            );
          }).join('');

        var qCardsHtml = filteredQs.map(function (q, idx) {
          var s = stopsById[q.stopId];
          var badge = !filterId && s
            ? '<div style="font-size:11px;font-weight:800;color:var(--marwan-neon);margin-bottom:-4px;">' + s.orderIndex + '. ' + esc(isAr ? s.titleAr : s.titleEn) + '</div>'
            : '';
          return badge + renderQuizCardHtml(q, idx + 1, state.quizSelectedAnswers[q.id], lang, state.preferences.creatorEditMode);
        }).join('');

        bodyHtml =
          '<div class="stop-chips-rail" style="padding:2px 0;">' + filterPills + '</div>' +
          '<div class="row-between" style="flex-wrap:wrap;">' +
          '  <div class="glass-pill" style="cursor:default;color:var(--cairo-gold);">' + (isAr ? 'النتيجة: ' : 'Score: ') + correctCount + ' / ' + filteredQs.length + '</div>' +
          '  <div class="row-gap">' +
          (answeredCount > 0 ? '<button type="button" class="glass-pill" id="reset-filtered-quiz-btn">' + (isAr ? 'إعادة' : 'Reset') + '</button>' : '') +
          (state.preferences.creatorEditMode ? '<button type="button" class="glass-pill active-neon" id="add-quiz-question-btn">' + (isAr ? '+ إضافة سؤال' : '+ Add Question') + '</button>' : '') +
          '  </div>' +
          '</div>' +
          (qCardsHtml || '<div style="color:var(--muted-sage);text-align:center;padding:24px;">' + (isAr ? 'لا توجد أسئلة لهذا التصنيف بعد.' : 'No quiz questions in this filter yet.') + '</div>');
      }

      modalRoot.innerHTML =
        '<div class="modal-backdrop" dir="' + dir + '">' +
        '  <div class="modal-sheet">' +
        '    <div class="modal-header">' +
        '      <div class="tab-bar" style="flex:1;">' +
        '        <button type="button" class="tab-btn ' + (tab === 0 ? 'active' : '') + '" data-pq-tab="0">🏆 ' + (isAr ? 'جواز الشارع' : 'Passport') + '</button>' +
        '        <button type="button" class="tab-btn ' + (tab === 1 ? 'active' : '') + '" data-pq-tab="1">❓ ' + (isAr ? 'اختبار التراث' : 'Quiz') + '</button>' +
        '      </div>' +
        '      <button type="button" class="glass-circle sm" data-close-modal aria-label="Close">✕</button>' +
        '    </div>' +
        '    <div class="modal-body">' + bodyHtml + '</div>' +
        '  </div>' +
        '</div>';

      bindBackdropClose(modalRoot);
      modalRoot.querySelectorAll('[data-pq-tab]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          activeModal.tab = parseInt(btn.getAttribute('data-pq-tab'), 10);
          render();
        });
      });
      modalRoot.querySelectorAll('[data-jump-stop]').forEach(function (card) {
        card.addEventListener('click', function () {
          var idx = parseInt(card.getAttribute('data-jump-stop'), 10);
          close();
          jumpToStopIndex(idx);
        });
      });
      modalRoot.querySelectorAll('[data-quiz-filter]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          activeModal.stopFilterId = btn.getAttribute('data-quiz-filter') || null;
          render();
        });
      });
      bindQuizEvents(modalRoot, activeModal.stopFilterId || (stops[0] && stops[0].id) || 'stop_01', false);

      var resetBtn = modalRoot.querySelector('#reset-filtered-quiz-btn');
      if (resetBtn) {
        resetBtn.addEventListener('click', function () {
          var ids = (activeModal.stopFilterId
            ? state.quizQuestions.filter(function (q) { return q.stopId === activeModal.stopFilterId; })
            : state.quizQuestions).map(function (q) { return q.id; });
          store.resetQuizAnswers(ids);
        });
      }
      var addQBtn = modalRoot.querySelector('#add-quiz-question-btn');
      if (addQBtn) {
        addQBtn.addEventListener('click', function () {
          activeModal = {
            type: 'quiz_editor',
            returnTo: { type: 'passport_quiz', tab: 1, stopFilterId: activeModal.stopFilterId },
            isNew: true,
            question: {
              id: '',
              stopId: activeModal.stopFilterId || (stops[0] ? stops[0].id : 'stop_01'),
              orderIndex: state.quizQuestions.length + 1,
              questionEn: '',
              questionAr: '',
              optionsEn: ['', '', ''],
              optionsAr: ['', '', ''],
              correctIndex: 0,
              explanationEn: '',
              explanationAr: ''
            }
          };
          render();
        });
      }
    }

    function bindQuizEvents(container, defaultStopId, returnToStopDetail) {
      container.querySelectorAll('[data-quiz-answer]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          var qId = btn.getAttribute('data-quiz-answer');
          var optIdx = parseInt(btn.getAttribute('data-opt-idx'), 10);
          store.recordQuizAnswer(qId, optIdx);
        });
      });
      container.querySelectorAll('[data-quiz-delete]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          store.deleteQuizQuestion(btn.getAttribute('data-quiz-delete'));
          showToast(store.getState().preferences.preferredLanguage === 'ar' ? 'تم حذف السؤال' : 'Question deleted');
        });
      });
      container.querySelectorAll('[data-quiz-edit]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          var qId = btn.getAttribute('data-quiz-edit');
          var q = store.getState().quizQuestions.find(function (item) { return item.id === qId; });
          if (!q) return;
          activeModal = {
            type: 'quiz_editor',
            returnTo: returnToStopDetail
              ? { type: 'stop_detail', stopId: defaultStopId }
              : { type: 'passport_quiz', tab: 1, stopFilterId: activeModal.stopFilterId },
            isNew: false,
            question: JSON.parse(JSON.stringify(q))
          };
          render();
        });
      });
    }

    function renderQuizEditorModal(state, lang, dir) {
      var isAr = lang === 'ar';
      var q = activeModal.question;
      var stopOptions = state.stops.map(function (s) {
        return '<option value="' + esc(s.id) + '" ' + (q.stopId === s.id ? 'selected' : '') + '>' + s.orderIndex + '. ' + esc(isAr ? s.titleAr : s.titleEn) + '</option>';
      }).join('');

      modalRoot.innerHTML =
        '<div class="modal-backdrop" dir="' + dir + '">' +
        '  <div class="modal-sheet">' +
        '    <div class="modal-header">' +
        '      <div style="font-size:17px;font-weight:800;color:var(--cairo-gold);">' + (activeModal.isNew ? (isAr ? 'إضافة سؤال اختبار' : 'Add Quiz Question') : (isAr ? 'تعديل سؤال الاختبار' : 'Edit Quiz Question')) + '</div>' +
        '      <button type="button" class="glass-circle sm" id="qe-cancel">✕</button>' +
        '    </div>' +
        '    <form id="quiz-editor-form" class="modal-body">' +
        '      <label style="font-size:12px;color:var(--cairo-gold);">' + (isAr ? 'المعلم المرتبط' : 'Landmark') +
        '        <select class="glass-select" id="qe-stop">' + stopOptions + '</select>' +
        '      </label>' +
        '      <input class="glass-input" id="qe-q-ar" placeholder="' + (isAr ? 'السؤال بالعربية' : 'Question (Arabic)') + '" value="' + esc(q.questionAr) + '" />' +
        '      <input class="glass-input" id="qe-q-en" placeholder="' + (isAr ? 'السؤال بالإنجليزية' : 'Question (English)') + '" value="' + esc(q.questionEn) + '" />' +
        [0, 1, 2].map(function (i) {
          return (
            '<div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">' +
            '  <input class="glass-input" id="qe-opt-ar-' + i + '" placeholder="خيار ' + (i + 1) + ' (عربي)" value="' + esc((q.optionsAr && q.optionsAr[i]) || '') + '" />' +
            '  <input class="glass-input" id="qe-opt-en-' + i + '" placeholder="Option ' + (i + 1) + ' (EN)" value="' + esc((q.optionsEn && q.optionsEn[i]) || '') + '" />' +
            '</div>'
          );
        }).join('') +
        '      <label style="font-size:12px;color:var(--cairo-gold);">' + (isAr ? 'رقم الإجابة الصحيحة (1 - 3)' : 'Correct Answer Option') +
        '        <select class="glass-select" id="qe-correct">' +
        [0, 1, 2].map(function (i) {
          return '<option value="' + i + '" ' + (q.correctIndex === i ? 'selected' : '') + '>' + (isAr ? 'الخيار ' + (i + 1) : 'Option ' + (i + 1)) + '</option>';
        }).join('') +
        '        </select>' +
        '      </label>' +
        '      <input class="glass-input" id="qe-exp-ar" placeholder="' + (isAr ? 'الشرح بالعربية' : 'Explanation (Arabic)') + '" value="' + esc(q.explanationAr) + '" />' +
        '      <input class="glass-input" id="qe-exp-en" placeholder="' + (isAr ? 'الشرح بالإنجليزية' : 'Explanation (English)') + '" value="' + esc(q.explanationEn) + '" />' +
        '      <button type="submit" class="glass-pill active-neon" style="width:100%;padding:12px;">' + (isAr ? 'حفظ السؤال' : 'Save Question') + '</button>' +
        '    </form>' +
        '  </div>' +
        '</div>';

      modalRoot.querySelector('#qe-cancel').addEventListener('click', function () {
        activeModal = activeModal.returnTo;
        render();
      });

      modalRoot.querySelector('#quiz-editor-form').addEventListener('submit', function (ev) {
        ev.preventDefault();
        try {
          store.saveQuizQuestion({
            id: q.id,
            stopId: modalRoot.querySelector('#qe-stop').value,
            orderIndex: q.orderIndex,
            questionAr: modalRoot.querySelector('#qe-q-ar').value,
            questionEn: modalRoot.querySelector('#qe-q-en').value,
            optionsAr: [0, 1, 2].map(function (i) { return modalRoot.querySelector('#qe-opt-ar-' + i).value; }),
            optionsEn: [0, 1, 2].map(function (i) { return modalRoot.querySelector('#qe-opt-en-' + i).value; }),
            correctIndex: parseInt(modalRoot.querySelector('#qe-correct').value, 10),
            explanationAr: modalRoot.querySelector('#qe-exp-ar').value,
            explanationEn: modalRoot.querySelector('#qe-exp-en').value
          }, activeModal.isNew);
          showToast(isAr ? 'تم حفظ السؤال' : 'Question saved');
          activeModal = activeModal.returnTo;
          render();
        } catch (err) {
          showToast(err.message || 'Check question fields');
        }
      });
    }

    function renderSearchModal(state, lang, dir) {
      var isAr = lang === 'ar';
      var visitedSet = {};
      state.preferences.visitedStopIds.forEach(function (id) { visitedSet[id] = true; });
      var activeIdx = getActiveIndex();

      function buildResultsHtml(qStr) {
        var q = (qStr || '').trim().toLowerCase();
        var filtered = state.stops.map(function (s, idx) { return { idx: idx, stop: s }; }).filter(function (pair) {
          if (!q) return true;
          var s = pair.stop;
          return [s.titleAr, s.titleEn, s.subtitleAr, s.subtitleEn, s.eraAr, s.eraEn, s.descriptionAr, s.descriptionEn, s.narrationAr, s.narrationEn]
            .join(' ').toLowerCase().indexOf(q) !== -1;
        });
        if (!filtered.length) {
          return '<div style="text-align:center;color:var(--muted-sage);padding:24px;">' + (isAr ? 'لا توجد نتائج مطابقة' : 'No matching stops') + '</div>';
        }
        return filtered.map(function (pair) {
          var s = pair.stop;
          var isCurr = pair.idx === activeIdx;
          var isVis = Boolean(visitedSet[s.id]);
          return (
            '<div class="liquid-glass ' + (isCurr ? 'highlighted' : '') + '" data-search-jump="' + pair.idx + '" style="padding:12px;border-radius:18px;display:flex;align-items:center;gap:10px;cursor:pointer;">' +
            '  <div style="width:36px;height:36px;border-radius:50%;display:flex;align-items:center;justify-content:center;font-weight:800;background:' + (isCurr ? 'var(--marwan-neon)' : 'rgba(20,73,63,0.85)') + ';color:' + (isCurr ? 'var(--emerald-night)' : 'var(--cairo-gold)') + ';">' + s.orderIndex + '</div>' +
            '  <div style="flex:1;min-width:0;">' +
            '    <div style="font-size:14px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(isAr ? s.titleAr : s.titleEn) + '</div>' +
            '    <div style="font-size:12px;color:var(--cairo-gold);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(isAr ? s.eraAr : s.eraEn) + '</div>' +
            '  </div>' +
            '  <div style="font-size:12px;color:' + (isVis ? 'var(--marwan-neon)' : 'var(--muted-sage)') + ';">' + (isVis ? '✓' : '✈') + '</div>' +
            '</div>'
          );
        }).join('');
      }

      modalRoot.innerHTML =
        '<div class="modal-backdrop" dir="' + dir + '">' +
        '  <div class="modal-sheet">' +
        '    <div class="modal-header">' +
        '      <div style="font-size:18px;font-weight:800;color:var(--cairo-gold);">' + (isAr ? 'بحث وخريطة المحطات' : 'Search & Street Timeline') + '</div>' +
        '      <button type="button" class="glass-circle sm" data-close-modal aria-label="Close">✕</button>' +
        '    </div>' +
        '    <div class="modal-body">' +
        '      <input type="search" class="glass-input" id="search-stops-input" placeholder="' + (isAr ? 'ابحث باسم المعلم أو العصر...' : 'Search monument name or era...') + '" value="' + esc(searchQuery) + '" />' +
        '      <div id="search-results-list" style="display:flex;flex-direction:column;gap:8px;">' + buildResultsHtml(searchQuery) + '</div>' +
        '    </div>' +
        '  </div>' +
        '</div>';

      bindBackdropClose(modalRoot);
      var input = modalRoot.querySelector('#search-stops-input');
      var listEl = modalRoot.querySelector('#search-results-list');

      function wireResults() {
        listEl.querySelectorAll('[data-search-jump]').forEach(function (el) {
          el.addEventListener('click', function () {
            var idx = parseInt(el.getAttribute('data-search-jump'), 10);
            close();
            jumpToStopIndex(idx);
          });
        });
      }
      wireResults();
      input.focus();
      input.addEventListener('input', function () {
        searchQuery = input.value;
        listEl.innerHTML = buildResultsHtml(searchQuery);
        wireResults();
      });
    }

    function renderStopDetailModal(state, lang, dir) {
      var isAr = lang === 'ar';
      var stops = state.stops;
      var stopIdx = stops.findIndex(function (s) { return s.id === activeModal.stopId; });
      if (stopIdx === -1) { close(); return; }
      var stop = stops[stopIdx];
      var creatorEdit = state.preferences.creatorEditMode;
      var heroUrl = resolveUrlSync(stop.heroCustomUri) || Data.resolveHeroPhotoUrl(stop);
      var stopMedia = state.media.filter(function (m) { return m.stopId === stop.id; });
      var pictures = stopMedia.filter(function (m) { return m.mediaType === 'IMAGE'; });
      var audios = stopMedia.filter(function (m) { return m.mediaType === 'AUDIO'; });
      var videos = stopMedia.filter(function (m) { return m.mediaType === 'VIDEO'; });
      var scripts = stopMedia.filter(function (m) { return m.mediaType === 'LANGUAGE_FILE'; });
      var stopQs = state.quizQuestions.filter(function (q) { return q.stopId === stop.id; });
      var answeredQ = stopQs.filter(function (q) { return Object.prototype.hasOwnProperty.call(state.quizSelectedAnswers, q.id); }).length;
      var correctQ = stopQs.filter(function (q) { return state.quizSelectedAnswers[q.id] === q.correctIndex; }).length;
      var vState = voiceEngine.getState();
      var audioSnap = audioController.getSnapshot();
      var isReadingThis = vState.isSpeaking && vState.playingSourceLabel === 'tts' && vState.activeReadingStopId === stop.id;

      var studioHtml = '';
      if (creatorEdit) {
        studioHtml =
          '<div class="liquid-glass highlighted" style="padding:14px;display:flex;flex-direction:column;gap:10px;">' +
          '  <div style="font-size:15px;font-weight:800;color:var(--marwan-neon);">' + (isAr ? 'استوديو الوسائط — إضافة أو استبدال' : 'Media Studio — Add or Replace') + '</div>' +
          '  <div class="wrap-row">' +
          '    <button type="button" class="glass-pill active-gold" id="ms-add-img">🖼 ' + (isAr ? 'صورة' : 'Picture') + '</button>' +
          '    <button type="button" class="glass-pill active-neon" id="ms-add-aud">🎵 ' + (isAr ? 'ملف صوتي' : 'Audio') + '</button>' +
          '    <button type="button" class="glass-pill" id="ms-add-vid">🎬 ' + (isAr ? 'فيديو' : 'Video') + '</button>' +
          '    <button type="button" class="glass-pill" id="ms-add-lang">📄 ' + (isAr ? 'ملف لغة' : 'Language File') + '</button>' +
          '    <button type="button" class="glass-pill" id="ms-write-script">✍ ' + (isAr ? 'كتابة نص لغة' : 'Write Script') + '</button>' +
          '    <button type="button" class="glass-pill" id="ms-add-url">🔗 ' + (isAr ? 'إضافة رابط' : 'Add URL') + '</button>' +
          '  </div>' +
          '  <div class="liquid-glass" style="padding:10px 12px;border-radius:16px;display:flex;align-items:center;justify-content:space-between;gap:10px;">' +
          '    <div style="font-size:13px;font-weight:700;color:var(--limestone-cream);">' + (isRecordingMic ? (isAr ? 'جاري تسجيل الصوت...' : 'Recording microphone...') : (isAr ? 'تسجيل صوت المرشد مباشرة' : 'Record Guide Voice Note')) + '</div>' +
          '    <button type="button" class="glass-pill ' + (isRecordingMic ? 'active-neon' : 'active-gold') + '" id="ms-mic-btn">' + (isRecordingMic ? (isAr ? '⏹ حفظ التسجيل' : '⏹ Save') : (isAr ? '🎙 تسجيل' : '🎙 Record')) + '</button>' +
          '  </div>' +
          '</div>';
      } else if (stopMedia.length === 0) {
        studioHtml =
          '<div class="liquid-glass" style="padding:12px;font-size:13px;color:var(--muted-sage);">' +
          (isAr ? 'فعّل وضع «تعديل» بالأعلى لإضافة صور أو صوت أو فيديو أو ملفات لغة خاصة بهذه المحطة.' : "Tap 'Edit' in the top bar to attach custom pictures, audio files, videos, or language scripts to this stop.") +
          '</div>';
      }

      var galleryHtml = '';
      if (pictures.length) {
        galleryHtml += '<div style="font-weight:800;color:var(--cairo-gold);">' + (isAr ? 'الصور الإضافية (' + pictures.length + ')' : 'Gallery Pictures (' + pictures.length + ')') + '</div>';
        galleryHtml += pictures.map(function (p) {
          var src = resolveUrlSync(p.uri);
          return (
            '<div class="liquid-glass" style="padding:12px;border-radius:20px;display:flex;flex-direction:column;gap:8px;">' +
            (src ? '<img src="' + esc(src) + '" alt="' + esc(isAr ? p.titleAr : p.titleEn) + '" style="width:100%;height:190px;object-fit:cover;border-radius:14px;" />' : '') +
            '  <div class="row-between">' +
            '    <div><div style="font-weight:700;">' + esc(isAr ? p.titleAr : p.titleEn) + '</div>' +
            ((isAr ? p.captionAr : p.captionEn) ? '<div style="font-size:12px;color:var(--muted-sage);">' + esc(isAr ? p.captionAr : p.captionEn) + '</div>' : '') +
            '    </div>' +
            (creatorEdit ? '<div class="row-gap"><button type="button" class="glass-circle sm" data-media-edit="' + esc(p.id) + '">✎</button><button type="button" class="glass-circle sm" style="color:var(--rose-error)" data-media-del="' + esc(p.id) + '">🗑</button></div>' : '') +
            '  </div>' +
            '</div>'
          );
        }).join('');
      }

      if (audios.length) {
        galleryHtml += '<div style="font-weight:800;color:var(--cairo-gold);">' + (isAr ? 'الملفات الصوتية (' + audios.length + ')' : 'Audio Files (' + audios.length + ')') + '</div>';
        galleryHtml += audios.map(function (a) {
          var playingThis = audioSnap.playingMediaId === a.id && audioSnap.isPlaying;
          return (
            '<div class="liquid-glass" style="padding:12px;border-radius:20px;display:flex;align-items:center;justify-content:space-between;gap:10px;">' +
            '  <button type="button" class="glass-circle ' + (playingThis ? 'active-neon' : '') + '" data-play-audio="' + esc(a.id) + '">' + (playingThis ? '⏸' : '▶') + '</button>' +
            '  <div style="flex:1;min-width:0;">' +
            '    <div style="font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(isAr ? a.titleAr : a.titleEn) + '</div>' +
            '    <div style="font-size:12px;color:var(--cairo-gold);">' + esc(a.languageCode || 'bilingual') + '</div>' +
            '  </div>' +
            (creatorEdit ? '<div class="row-gap"><button type="button" class="glass-circle sm" data-media-edit="' + esc(a.id) + '">✎</button><button type="button" class="glass-circle sm" style="color:var(--rose-error)" data-media-del="' + esc(a.id) + '">🗑</button></div>' : '') +
            '</div>'
          );
        }).join('');
      }

      if (videos.length) {
        galleryHtml += '<div style="font-weight:800;color:var(--cairo-gold);">' + (isAr ? 'مقاطع الفيديو (' + videos.length + ')' : 'Videos (' + videos.length + ')') + '</div>';
        galleryHtml += videos.map(function (v) {
          var src = resolveUrlSync(v.uri);
          return (
            '<div class="liquid-glass" style="padding:12px;border-radius:20px;display:flex;flex-direction:column;gap:8px;">' +
            (src ? '<video src="' + esc(src) + '" controls playsinline style="width:100%;max-height:240px;border-radius:14px;background:#000;"></video>' : '') +
            '  <div class="row-between">' +
            '    <div style="font-weight:700;">' + esc(isAr ? v.titleAr : v.titleEn) + '</div>' +
            (creatorEdit ? '<div class="row-gap"><button type="button" class="glass-circle sm" data-media-edit="' + esc(v.id) + '">✎</button><button type="button" class="glass-circle sm" style="color:var(--rose-error)" data-media-del="' + esc(v.id) + '">🗑</button></div>' : '') +
            '  </div>' +
            '</div>'
          );
        }).join('');
      }

      if (scripts.length) {
        galleryHtml += '<div style="font-weight:800;color:var(--cairo-gold);">' + (isAr ? 'ملفات اللغة والنصوص (' + scripts.length + ')' : 'Language Input Files (' + scripts.length + ')') + '</div>';
        galleryHtml += scripts.map(function (sc) {
          return (
            '<div class="liquid-glass" style="padding:12px;border-radius:20px;display:flex;flex-direction:column;gap:6px;">' +
            '  <div class="row-between">' +
            '    <div style="font-weight:700;color:var(--marwan-neon);">' + esc(isAr ? sc.titleAr : sc.titleEn) + '</div>' +
            (creatorEdit ? '<div class="row-gap"><button type="button" class="glass-circle sm" data-media-edit="' + esc(sc.id) + '">✎</button><button type="button" class="glass-circle sm" style="color:var(--rose-error)" data-media-del="' + esc(sc.id) + '">🗑</button></div>' : '') +
            '  </div>' +
            '  <pre style="margin:0;white-space:pre-wrap;font-family:inherit;font-size:12.5px;color:var(--limestone-cream);max-height:150px;overflow:auto;">' + esc(sc.textContent) + '</pre>' +
            '</div>'
          );
        }).join('');
      }

      modalRoot.innerHTML =
        '<div class="modal-backdrop" dir="' + dir + '">' +
        '  <div class="modal-sheet wide">' +
        '    <div class="modal-header">' +
        '      <div style="font-size:18px;font-weight:800;color:var(--cairo-gold);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(isAr ? stop.titleAr : stop.titleEn) + '</div>' +
        '      <div class="row-gap">' +
        (creatorEdit ? '<button type="button" class="glass-circle sm" id="sd-edit-stop-btn" title="Edit Stop">✎</button>' : '') +
        '        <button type="button" class="glass-circle sm" data-close-modal aria-label="Close">✕</button>' +
        '      </div>' +
        '    </div>' +
        '    <div class="modal-body">' +
        (heroUrl ? '<div class="detail-hero" style="position:relative;height:220px;border-radius:20px;overflow:hidden;flex-shrink:0;"><img src="' + esc(heroUrl) + '" class="ken-burns" alt="' + esc(isAr ? stop.titleAr : stop.titleEn) + '" />' +
          (creatorEdit ? '<button type="button" class="glass-pill" id="sd-replace-hero" style="position:absolute;bottom:10px;inset-inline-end:10px;">🔄 ' + (isAr ? 'تغيير الصورة' : 'Replace Photo') + '</button>' : '') +
          '</div>' : '') +
        '      <div class="liquid-glass highlighted" style="padding:16px;display:flex;flex-direction:column;gap:12px;">' +
        '        <div class="row-gap">' +
        ElAshraf.Map.marwanAvatarSvg(48, vState.isSpeaking) +
        '          <div style="flex:1;min-width:0;">' +
        '            <div style="font-size:18px;font-weight:800;color:var(--cairo-gold);">' + esc(stop.titleAr) + '</div>' +
        '            <div style="font-size:14px;font-weight:600;color:var(--limestone-cream);">' + esc(stop.titleEn) + '</div>' +
        '          </div>' +
        '          <button type="button" class="glass-pill ' + (vState.isSpeaking ? 'active-neon' : '') + '" id="sd-voice-quick-btn">' +
        (vState.isSpeaking ? (isAr ? '⏹ إيقاف' : '⏹ Stop') : (isAr ? '🗣 استمع' : '🗣 Voice')) +
        '          </button>' +
        '        </div>' +
        ((stop.eraAr || stop.eraEn) ? '<div style="font-size:13px;font-weight:700;color:var(--marwan-neon);">' + esc(stop.eraAr + '  •  ' + stop.eraEn) + '</div>' : '') +
        '        <div style="font-size:15px;line-height:1.55;">' + esc(isAr ? stop.narrationAr : stop.narrationEn) + '</div>' +
        '        <div class="liquid-glass dossier-box">' + renderDossierHtml(isAr ? stop.descriptionAr : stop.descriptionEn, false) + '</div>' +
        '        <div class="row-gap">' +
        '          <button type="button" class="glass-pill ' + (isReadingThis ? 'active-neon' : '') + '" style="flex:1;color:' + (isReadingThis ? 'var(--emerald-night)' : 'var(--cairo-gold)') + ';" id="sd-read-full-btn">' +
        (isReadingThis ? (isAr ? '⏹ إيقاف القراءة' : '⏹ Stop Reading') : (isAr ? '🗣 اقرأ كل المعلومات' : '🗣 Read Full Info')) +
        '          </button>' +
        '          <button type="button" class="glass-pill" id="sd-voice-panel-btn">🎧 ' + (isAr ? 'المساعد الصوتي' : 'Voice Panel') + '</button>' +
        '        </div>' +
        (creatorEdit ? '<button type="button" class="glass-pill" id="sd-edit-texts-btn" style="width:100%;">✎ ' + (isAr ? 'تعديل النصوص العربية والإنجليزية والموقع' : 'Edit English & Arabic Texts & Map Pin') + '</button>' : '') +
        '      </div>' +
        '      <div class="row-between" style="flex-wrap:wrap;">' +
        '        <div style="font-size:16px;font-weight:800;color:var(--cairo-gold);">' + (isAr ? 'اختبار المعلم (' + stopQs.length + ')' : 'Landmark Quiz (' + stopQs.length + ')') + '</div>' +
        '        <div class="row-gap">' +
        '          <div class="glass-pill" style="cursor:default;color:var(--marwan-neon);">' + (isAr ? 'النتيجة: ' : 'Score: ') + correctQ + ' / ' + stopQs.length + '</div>' +
        (answeredQ > 0 ? '<button type="button" class="glass-pill" id="sd-reset-quiz">' + (isAr ? 'إعادة' : 'Reset') + '</button>' : '') +
        (creatorEdit ? '<button type="button" class="glass-pill active-neon" id="sd-add-quiz">' + (isAr ? '+ سؤال' : '+ Question') + '</button>' : '') +
        '        </div>' +
        '      </div>' +
        (stopQs.map(function (q, i) { return renderQuizCardHtml(q, i + 1, state.quizSelectedAnswers[q.id], lang, creatorEdit); }).join('') ||
          '<div class="liquid-glass" style="padding:12px;color:var(--muted-sage);font-size:13px;">' + (isAr ? 'لا توجد أسئلة اختبار لهذه المحطة بعد.' : 'No quiz questions for this landmark yet.') + '</div>') +
        studioHtml +
        galleryHtml +
        '    </div>' +
        '  </div>' +
        '</div>';

      bindBackdropClose(modalRoot);
      bindQuizEvents(modalRoot, stop.id, true);

      var voiceQuick = modalRoot.querySelector('#sd-voice-quick-btn');
      if (voiceQuick) {
        voiceQuick.addEventListener('click', function () {
          atmosphere.unlock();
          if (vState.isSpeaking) voiceEngine.stop();
          else voiceEngine.playStopNarration(stop, stopMedia, lang);
        });
      }

      var readFull = modalRoot.querySelector('#sd-read-full-btn');
      if (readFull) {
        readFull.addEventListener('click', function () {
          atmosphere.unlock();
          if (isReadingThis) voiceEngine.stop();
          else voiceEngine.readStopFullInfo(stop, stopIdx, stops.length, voiceEngine.effectiveLanguage(lang), stops, jumpToStopIndex);
        });
      }

      var voicePanel = modalRoot.querySelector('#sd-voice-panel-btn');
      if (voicePanel) voicePanel.addEventListener('click', openVoiceAssistant);

      var resetStopQ = modalRoot.querySelector('#sd-reset-quiz');
      if (resetStopQ) resetStopQ.addEventListener('click', function () {
        store.resetQuizAnswers(stopQs.map(function (q) { return q.id; }));
      });

      var addStopQ = modalRoot.querySelector('#sd-add-quiz');
      if (addStopQ) addStopQ.addEventListener('click', function () {
        activeModal = {
          type: 'quiz_editor',
          returnTo: { type: 'stop_detail', stopId: stop.id },
          isNew: true,
          question: {
            id: '',
            stopId: stop.id,
            orderIndex: state.quizQuestions.length + 1,
            questionEn: '',
            questionAr: '',
            optionsEn: ['', '', ''],
            optionsAr: ['', '', ''],
            correctIndex: 0,
            explanationEn: '',
            explanationAr: ''
          }
        };
        render();
      });

      var editBtn1 = modalRoot.querySelector('#sd-edit-stop-btn');
      var editBtn2 = modalRoot.querySelector('#sd-edit-texts-btn');
      if (editBtn1) editBtn1.addEventListener('click', function () { openStopEditor(stop.id); });
      if (editBtn2) editBtn2.addEventListener('click', function () { openStopEditor(stop.id); });

      var repHero = modalRoot.querySelector('#sd-replace-hero');
      if (repHero) {
        repHero.addEventListener('click', function () {
          pickLocalFile('image/*', function (file) {
            MediaBlobStore.saveFile(file).then(function (uri) {
              if (stop.heroCustomUri) MediaBlobStore.deleteBlob(stop.heroCustomUri);
              store.saveStop(Object.assign({}, stop, { heroCustomUri: uri, heroHidden: false }), false);
              showToast(isAr ? 'تم تحديث صورة المعلم' : 'Monument photo updated');
            });
          });
        });
      }

      function wireMediaAddFile(btnId, accept, mediaType, defEn, defAr) {
        var b = modalRoot.querySelector(btnId);
        if (!b) return;
        b.addEventListener('click', function () {
          pickLocalFile(accept, function (file) {
            MediaBlobStore.saveFile(file).then(function (uri) {
              store.saveMediaItem(stop.id, {
                stopId: stop.id,
                mediaType: mediaType,
                titleEn: file.name ? file.name.replace(/\.[^/.]+$/, '') : defEn,
                titleAr: file.name ? file.name.replace(/\.[^/.]+$/, '') : defAr,
                uri: uri,
                mimeType: file.type || '',
                languageCode: 'bilingual',
                textContent: '',
                orderIndex: stopMedia.length
              }, true);
              showToast(isAr ? 'تمت إضافة الملف بنجاح' : 'Media added');
            });
          });
        });
      }

      wireMediaAddFile('#ms-add-img', 'image/*', 'IMAGE', 'Monument Photo', 'صورة للمعلم');
      wireMediaAddFile('#ms-add-aud', 'audio/*', 'AUDIO', 'Audio Track', 'ملف صوتي');
      wireMediaAddFile('#ms-add-vid', 'video/*', 'VIDEO', 'Tour Video', 'فيديو الجولة');

      var addLangBtn = modalRoot.querySelector('#ms-add-lang');
      if (addLangBtn) {
        addLangBtn.addEventListener('click', function () {
          pickLocalFile('.txt,.json,text/*,application/json', function (file) {
            var reader = new FileReader();
            reader.onload = function () {
              store.saveMediaItem(stop.id, {
                stopId: stop.id,
                mediaType: 'LANGUAGE_FILE',
                titleEn: file.name || 'Language File',
                titleAr: file.name || 'ملف لغة',
                uri: '',
                mimeType: file.type || 'text/plain',
                languageCode: 'bilingual',
                textContent: String(reader.result || ''),
                orderIndex: stopMedia.length
              }, true);
              showToast(isAr ? 'تم استيراد نص اللغة' : 'Language script added');
            };
            reader.readAsText(file);
          });
        });
      }

      var writeScript = modalRoot.querySelector('#ms-write-script');
      if (writeScript) {
        writeScript.addEventListener('click', function () {
          activeModal = {
            type: 'media_editor',
            returnTo: { type: 'stop_detail', stopId: stop.id },
            isNew: true,
            item: {
              stopId: stop.id,
              mediaType: 'LANGUAGE_FILE',
              titleEn: 'Bilingual Transcript',
              titleAr: 'نص ثنائي اللغة',
              captionEn: '',
              captionAr: '',
              uri: '',
              languageCode: 'bilingual',
              textContent: 'AR: ' + stop.narrationAr + '\n\nEN: ' + stop.narrationEn,
              orderIndex: stopMedia.length
            }
          };
          render();
        });
      }

      var addUrl = modalRoot.querySelector('#ms-add-url');
      if (addUrl) {
        addUrl.addEventListener('click', function () {
          activeModal = {
            type: 'media_editor',
            returnTo: { type: 'stop_detail', stopId: stop.id },
            isNew: true,
            item: {
              stopId: stop.id,
              mediaType: 'IMAGE',
              titleEn: 'External Media URL',
              titleAr: 'رابط خارجي',
              captionEn: '',
              captionAr: '',
              uri: '',
              languageCode: 'bilingual',
              textContent: '',
              orderIndex: stopMedia.length
            }
          };
          render();
        });
      }

      var micBtn = modalRoot.querySelector('#ms-mic-btn');
      if (micBtn) {
        micBtn.addEventListener('click', function () {
          if (isRecordingMic && mediaRecorder) {
            mediaRecorder.stop();
            return;
          }
          if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia || !global.MediaRecorder) {
            showToast(isAr ? 'تسجيل الميكروفون غير متاح في هذا المتصفح' : 'Microphone recording is not available in this browser');
            return;
          }
          navigator.mediaDevices.getUserMedia({ audio: true }).then(function (stream) {
            atmosphere.setPausedForCapture(true);
            recordedChunks = [];
            mediaRecorder = new MediaRecorder(stream);
            mediaRecorder.ondataavailable = function (e) {
              if (e.data && e.data.size > 0) recordedChunks.push(e.data);
            };
            mediaRecorder.onstop = function () {
              atmosphere.setPausedForCapture(false);
              stream.getTracks().forEach(function (t) { t.stop(); });
              isRecordingMic = false;
              var blob = new Blob(recordedChunks, { type: mediaRecorder.mimeType || 'audio/webm' });
              MediaBlobStore.saveFile(blob).then(function (uri) {
                store.saveMediaItem(stop.id, {
                  stopId: stop.id,
                  mediaType: 'AUDIO',
                  titleEn: 'Recorded Voice — ' + stop.titleEn,
                  titleAr: 'تسجيل صوتي — ' + stop.titleAr,
                  uri: uri,
                  mimeType: blob.type,
                  languageCode: lang,
                  textContent: '',
                  orderIndex: stopMedia.length
                }, true);
                showToast(isAr ? 'تم حفظ التسجيل الصوتي' : 'Voice recording saved');
              });
            };
            isRecordingMic = true;
            mediaRecorder.start();
            render();
          }).catch(function () {
            atmosphere.setPausedForCapture(false);
            showToast(isAr ? 'يرجى السماح بصلاحية الميكروفون' : 'Microphone permission is needed to record');
          });
        });
      }

      modalRoot.querySelectorAll('[data-play-audio]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          atmosphere.unlock();
          var mId = btn.getAttribute('data-play-audio');
          var item = stopMedia.find(function (m) { return m.id === mId; });
          if (!item) return;
          MediaBlobStore.getObjectUrl(item.uri).then(function (src) {
            if (src) audioController.playUrl(item.id, src);
          });
        });
      });

      modalRoot.querySelectorAll('[data-media-del]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          store.deleteMediaItem(btn.getAttribute('data-media-del'));
          showToast(isAr ? 'تم حذف الملف' : 'Media deleted');
        });
      });

      modalRoot.querySelectorAll('[data-media-edit]').forEach(function (btn) {
        btn.addEventListener('click', function () {
          var mId = btn.getAttribute('data-media-edit');
          var item = stopMedia.find(function (m) { return m.id === mId; });
          if (!item) return;
          activeModal = {
            type: 'media_editor',
            returnTo: { type: 'stop_detail', stopId: stop.id },
            isNew: false,
            item: JSON.parse(JSON.stringify(item))
          };
          render();
        });
      });
    }

    function renderMediaEditorModal(state, lang, dir) {
      var isAr = lang === 'ar';
      var item = activeModal.item;
      modalRoot.innerHTML =
        '<div class="modal-backdrop" dir="' + dir + '">' +
        '  <div class="modal-sheet">' +
        '    <div class="modal-header">' +
        '      <div style="font-size:17px;font-weight:800;color:var(--cairo-gold);">' + (activeModal.isNew ? (isAr ? 'إضافة وسائط' : 'Add Media Item') : (isAr ? 'تعديل الوسائط' : 'Edit Media Item')) + '</div>' +
        '      <button type="button" class="glass-circle sm" id="me-cancel">✕</button>' +
        '    </div>' +
        '    <form id="media-editor-form" class="modal-body">' +
        '      <label style="font-size:12px;color:var(--cairo-gold);">' + (isAr ? 'النوع' : 'Media Type') +
        '        <select class="glass-select" id="me-type">' +
        ['IMAGE', 'AUDIO', 'VIDEO', 'LANGUAGE_FILE'].map(function (t) {
          return '<option value="' + t + '" ' + (item.mediaType === t ? 'selected' : '') + '>' + t + '</option>';
        }).join('') +
        '        </select>' +
        '      </label>' +
        '      <input class="glass-input" id="me-title-ar" placeholder="' + (isAr ? 'العنوان بالعربية' : 'Title (Arabic)') + '" value="' + esc(item.titleAr) + '" />' +
        '      <input class="glass-input" id="me-title-en" placeholder="' + (isAr ? 'العنوان بالإنجليزية' : 'Title (English)') + '" value="' + esc(item.titleEn) + '" />' +
        '      <input class="glass-input" id="me-uri" placeholder="' + (isAr ? 'الرابط أو مسار الملف' : 'Media URL or File URI') + '" value="' + esc(item.uri) + '" />' +
        '      <textarea class="glass-textarea" id="me-text" placeholder="' + (isAr ? 'محتوى النص / السكربت' : 'Language Script / Notes') + '">' + esc(item.textContent) + '</textarea>' +
        '      <button type="submit" class="glass-pill active-neon" style="width:100%;padding:12px;">' + (isAr ? 'حفظ' : 'Save Media') + '</button>' +
        '    </form>' +
        '  </div>' +
        '</div>';

      modalRoot.querySelector('#me-cancel').addEventListener('click', function () {
        activeModal = activeModal.returnTo;
        render();
      });

      modalRoot.querySelector('#media-editor-form').addEventListener('submit', function (ev) {
        ev.preventDefault();
        store.saveMediaItem(item.stopId, Object.assign({}, item, {
          mediaType: modalRoot.querySelector('#me-type').value,
          titleAr: modalRoot.querySelector('#me-title-ar').value,
          titleEn: modalRoot.querySelector('#me-title-en').value,
          uri: modalRoot.querySelector('#me-uri').value,
          textContent: modalRoot.querySelector('#me-text').value
        }), activeModal.isNew);
        showToast(isAr ? 'تم حفظ الملف بنجاح' : 'Media saved');
        activeModal = activeModal.returnTo;
        render();
      });
    }

    function renderStopEditorModal(state, lang, dir) {
      var isAr = lang === 'ar';
      var existing = activeModal.stopId
        ? state.stops.find(function (s) { return s.id === activeModal.stopId; })
        : null;
      var isNew = !existing;
      var draft = existing
        ? JSON.parse(JSON.stringify(existing))
        : {
          id: '',
          orderIndex: state.stops.length + 1,
          titleEn: '',
          titleAr: '',
          subtitleEn: '',
          subtitleAr: '',
          eraEn: '',
          eraAr: '',
          descriptionEn: '',
          descriptionAr: '',
          narrationEn: '',
          narrationAr: '',
          mapX: 0.5,
          mapY: 0.5,
          heroDrawableKey: 'ic_launcher_art',
          heroCustomUri: '',
          heroHidden: false
        };

      modalRoot.innerHTML =
        '<div class="modal-backdrop" dir="' + dir + '">' +
        '  <div class="modal-sheet wide">' +
        '    <div class="modal-header">' +
        '      <div style="font-size:18px;font-weight:800;color:var(--cairo-gold);">' + (isNew ? (isAr ? 'إضافة محطة جديدة' : 'Add Tour Stop') : (isAr ? 'تعديل المحطة والموقع' : 'Edit Stop & Map Pin')) + '</div>' +
        '      <button type="button" class="glass-circle sm" data-close-modal aria-label="Close">✕</button>' +
        '    </div>' +
        '    <form id="stop-editor-form" class="modal-body">' +
        '      <div style="display:grid;grid-template-columns:120px 1fr;gap:10px;align-items:end;">' +
        '        <label style="font-size:12px;color:var(--cairo-gold);">' + (isAr ? 'الترتيب' : 'Order #') +
        '          <input type="number" min="1" max="500" class="glass-input" id="se-order" value="' + draft.orderIndex + '" />' +
        '        </label>' +
        '        <label style="font-size:12px;color:var(--cairo-gold);">' + (isAr ? 'العنوان بالعربية' : 'Title (Arabic)') +
        '          <input class="glass-input" id="se-title-ar" value="' + esc(draft.titleAr) + '" />' +
        '        </label>' +
        '      </div>' +
        '      <label style="font-size:12px;color:var(--cairo-gold);">' + (isAr ? 'العنوان بالإنجليزية' : 'Title (English)') +
        '        <input class="glass-input" id="se-title-en" value="' + esc(draft.titleEn) + '" />' +
        '      </label>' +
        '      <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">' +
        '        <input class="glass-input" id="se-sub-ar" placeholder="' + (isAr ? 'عنوان فرعي (عربي)' : 'Subtitle (AR)') + '" value="' + esc(draft.subtitleAr) + '" />' +
        '        <input class="glass-input" id="se-sub-en" placeholder="' + (isAr ? 'عنوان فرعي (EN)' : 'Subtitle (EN)') + '" value="' + esc(draft.subtitleEn) + '" />' +
        '      </div>' +
        '      <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">' +
        '        <input class="glass-input" id="se-era-ar" placeholder="' + (isAr ? 'الحقبة التاريخية (عربي)' : 'Era (AR)') + '" value="' + esc(draft.eraAr) + '" />' +
        '        <input class="glass-input" id="se-era-en" placeholder="' + (isAr ? 'الحقبة التاريخية (EN)' : 'Era (EN)') + '" value="' + esc(draft.eraEn) + '" />' +
        '      </div>' +
        '      <textarea class="glass-textarea" id="se-narr-ar" placeholder="' + (isAr ? 'كلام المرشد مروان بالعربية' : 'Marwan Narration (AR)') + '">' + esc(draft.narrationAr) + '</textarea>' +
        '      <textarea class="glass-textarea" id="se-narr-en" placeholder="' + (isAr ? 'كلام المرشد مروان بالإنجليزية' : 'Marwan Narration (EN)') + '">' + esc(draft.narrationEn) + '</textarea>' +
        '      <textarea class="glass-textarea" id="se-desc-ar" placeholder="' + (isAr ? 'الملف التاريخي الكامل بالعربية' : 'Full History & Architecture (AR)') + '">' + esc(draft.descriptionAr) + '</textarea>' +
        '      <textarea class="glass-textarea" id="se-desc-en" placeholder="' + (isAr ? 'الملف التاريخي الكامل بالإنجليزية' : 'Full History & Architecture (EN)') + '">' + esc(draft.descriptionEn) + '</textarea>' +
        '      <div class="liquid-glass" style="padding:12px;border-radius:18px;">' +
        '        <div class="row-between" style="margin-bottom:8px;">' +
        '          <div style="font-size:13px;font-weight:800;color:var(--marwan-neon);">📍 ' + (isAr ? 'اضغط على الخريطة لتحديد الدبوس' : 'Tap map to move pin location') + '</div>' +
        '          <div id="se-coord-label" style="font-size:12px;color:var(--cairo-gold);">X: ' + draft.mapX.toFixed(2) + ' • Y: ' + draft.mapY.toFixed(2) + '</div>' +
        '        </div>' +
        '        <div id="se-pin-picker" style="position:relative;width:100%;height:190px;border-radius:14px;overflow:hidden;cursor:crosshair;direction:ltr;">' +
        '          <img src="' + (ElAshraf.resolveAsset ? ElAshraf.resolveAsset('assets/photos/map_el_ashraf_bg.png') : 'assets/photos/map_el_ashraf_bg.png') + '" style="width:100%;height:100%;object-fit:cover;opacity:0.75;" alt="Pin Picker" />' +
        '          <div id="se-pin-dot" style="position:absolute;left:' + (draft.mapX * 100) + '%;top:' + (draft.mapY * 100) + '%;transform:translate(-50%,-50%);width:26px;height:26px;border-radius:50%;background:var(--marwan-neon);color:var(--emerald-night);display:flex;align-items:center;justify-content:center;font-weight:900;box-shadow:0 0 14px var(--marwan-neon);">' + draft.orderIndex + '</div>' +
        '        </div>' +
        '      </div>' +
        '      <div class="wrap-row">' +
        '        <button type="button" class="glass-pill" id="se-upload-photo">🖼 ' + (isAr ? 'تغيير صورة المعلم' : 'Upload Hero Photo') + '</button>' +
        '        <button type="button" class="glass-pill" id="se-toggle-hide">' + (draft.heroHidden ? (isAr ? 'إظهار الصورة' : 'Show Photo') : (isAr ? 'إخفاء الصورة' : 'Hide Photo')) + '</button>' +
        (!isNew ? '<button type="button" class="glass-pill" id="se-delete-stop" style="color:var(--rose-error);">🗑 ' + (isAr ? 'حذف المحطة' : 'Delete Stop') + '</button>' : '') +
        '      </div>' +
        '      <button type="submit" class="glass-pill active-neon" style="width:100%;padding:13px;">' + (isAr ? '✓ حفظ المحطة' : '✓ Save Stop') + '</button>' +
        '    </form>' +
        '  </div>' +
        '</div>';

      bindBackdropClose(modalRoot);

      var picker = modalRoot.querySelector('#se-pin-picker');
      var dot = modalRoot.querySelector('#se-pin-dot');
      var coordLabel = modalRoot.querySelector('#se-coord-label');
      picker.addEventListener('click', function (ev) {
        var rect = picker.getBoundingClientRect();
        draft.mapX = Math.max(0.05, Math.min(0.95, (ev.clientX - rect.left) / rect.width));
        draft.mapY = Math.max(0.06, Math.min(0.94, (ev.clientY - rect.top) / rect.height));
        dot.style.left = (draft.mapX * 100) + '%';
        dot.style.top = (draft.mapY * 100) + '%';
        coordLabel.textContent = 'X: ' + draft.mapX.toFixed(2) + ' • Y: ' + draft.mapY.toFixed(2);
      });

      modalRoot.querySelector('#se-upload-photo').addEventListener('click', function () {
        pickLocalFile('image/*', function (file) {
          MediaBlobStore.saveFile(file).then(function (uri) {
            draft.heroCustomUri = uri;
            draft.heroHidden = false;
            showToast(isAr ? 'تم اختيار الصورة — اضغط حفظ للتأكيد' : 'Photo staged — tap Save to apply');
          });
        });
      });

      var hideBtn = modalRoot.querySelector('#se-toggle-hide');
      hideBtn.addEventListener('click', function () {
        draft.heroHidden = !draft.heroHidden;
        hideBtn.textContent = draft.heroHidden ? (isAr ? 'إظهار الصورة' : 'Show Photo') : (isAr ? 'إخفاء الصورة' : 'Hide Photo');
      });

      var delBtn = modalRoot.querySelector('#se-delete-stop');
      if (delBtn) {
        delBtn.addEventListener('click', function () {
          store.deleteStop(draft.id);
          showToast(isAr ? 'تم حذف المحطة' : 'Stop deleted');
          close();
        });
      }

      modalRoot.querySelector('#stop-editor-form').addEventListener('submit', function (ev) {
        ev.preventDefault();
        try {
          store.saveStop({
            id: draft.id,
            orderIndex: parseInt(modalRoot.querySelector('#se-order').value, 10) || 1,
            titleAr: modalRoot.querySelector('#se-title-ar').value,
            titleEn: modalRoot.querySelector('#se-title-en').value,
            subtitleAr: modalRoot.querySelector('#se-sub-ar').value,
            subtitleEn: modalRoot.querySelector('#se-sub-en').value,
            eraAr: modalRoot.querySelector('#se-era-ar').value,
            eraEn: modalRoot.querySelector('#se-era-en').value,
            narrationAr: modalRoot.querySelector('#se-narr-ar').value,
            narrationEn: modalRoot.querySelector('#se-narr-en').value,
            descriptionAr: modalRoot.querySelector('#se-desc-ar').value,
            descriptionEn: modalRoot.querySelector('#se-desc-en').value,
            mapX: draft.mapX,
            mapY: draft.mapY,
            heroDrawableKey: draft.heroDrawableKey,
            heroCustomUri: draft.heroCustomUri,
            heroHidden: draft.heroHidden
          }, isNew);
          showToast(isAr ? 'تم حفظ المحطة بنجاح' : 'Stop saved');
          close();
        } catch (err) {
          showToast(err.message || 'Title required');
        }
      });
    }

    function pickLocalFile(accept, onFile) {
      var input = document.createElement('input');
      input.type = 'file';
      input.accept = accept;
      input.onchange = function () {
        if (input.files && input.files[0]) onFile(input.files[0]);
      };
      input.click();
    }

    return {
      render: render,
      close: close,
      isOpen: function () { return Boolean(activeModal); },
      openStopDetail: openStopDetail,
      openPassportQuiz: openPassportQuiz,
      openSearchTimeline: openSearchTimeline,
      openVoiceAssistant: openVoiceAssistant,
      openStopEditor: openStopEditor
    };
  }

  ElAshraf.Modals = {
    createModalsController: createModalsController,
    renderDossierHtml: renderDossierHtml,
    resolveUrlSync: resolveUrlSync
  };
})(window);
