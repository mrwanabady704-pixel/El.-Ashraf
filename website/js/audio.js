(function (global) {
  'use strict';

  var ElAshraf = (global.ElAshraf = global.ElAshraf || {});

  function createAtmosphereAudio() {
    var NORMAL_VOL = 0.34;
    var DUCKED_VOL = 0.08;

    function assetUrl(p) {
      return ElAshraf.resolveAsset ? ElAshraf.resolveAsset(p) : p;
    }

    var bgm = null;
    var whoosh = null;

    function ensureBgm() {
      if (!bgm) {
        bgm = new Audio(assetUrl('assets/audio/bg_soundtrack_city5.mp3'));
        bgm.loop = true;
        bgm.preload = 'none';
        bgm.volume = NORMAL_VOL;
      }
      return bgm;
    }

    function ensureWhoosh() {
      if (!whoosh) {
        whoosh = new Audio(assetUrl('assets/audio/sfx_marwan_whoosh.mp3'));
        whoosh.preload = 'none';
        whoosh.volume = 0.56;
      }
      return whoosh;
    }

    var musicEnabled = true;
    var sfxEnabled = true;
    var isDucked = false;
    var isPausedForCapture = false;
    var userUnlocked = false;
    var fadeTimer = null;

    function targetVolume() {
      return isDucked ? DUCKED_VOL : NORMAL_VOL;
    }

    function rampBgmVolume(target) {
      if (!bgm) return;
      if (fadeTimer) {
        clearInterval(fadeTimer);
        fadeTimer = null;
      }
      var start = bgm.volume;
      var steps = 8;
      var step = 0;
      fadeTimer = setInterval(function () {
        if (!bgm) {
          clearInterval(fadeTimer);
          fadeTimer = null;
          return;
        }
        step += 1;
        var ratio = step / steps;
        bgm.volume = Math.max(0, Math.min(1, start + (target - start) * ratio));
        if (step >= steps) {
          clearInterval(fadeTimer);
          fadeTimer = null;
        }
      }, 36);
    }

    function syncPlayback() {
      if (musicEnabled && !isPausedForCapture && userUnlocked) {
        var player = ensureBgm();
        rampBgmVolume(targetVolume());
        if (player.paused) {
          player.play().catch(function () {});
        }
      } else if (bgm && !bgm.paused) {
        bgm.pause();
      }
    }

    function unlockFromGesture() {
      if (!userUnlocked) {
        userUnlocked = true;
        syncPlayback();
      }
    }

    global.addEventListener('pointerdown', unlockFromGesture, { passive: true });
    global.addEventListener('keydown', unlockFromGesture, { passive: true });

    return {
      unlock: unlockFromGesture,
      setMusicEnabled: function (enabled) {
        musicEnabled = Boolean(enabled);
        syncPlayback();
      },
      setSfxEnabled: function (enabled) {
        sfxEnabled = Boolean(enabled);
      },
      setDucked: function (ducked) {
        isDucked = Boolean(ducked);
        if (musicEnabled && !isPausedForCapture && userUnlocked) {
          rampBgmVolume(targetVolume());
        }
      },
      setPausedForCapture: function (paused) {
        isPausedForCapture = Boolean(paused);
        syncPlayback();
      },
      playTransitionWhoosh: function (forcePreview) {
        if (!forcePreview && !sfxEnabled) return;
        unlockFromGesture();
        try {
          var sfx = ensureWhoosh();
          sfx.currentTime = 0;
          sfx.play().catch(function () {});
        } catch (_) {}
      }
    };
  }

  function createCustomAudioController(onStateChange) {
    var audioEl = new Audio();
    var playingMediaId = null;
    var isPlaying = false;
    var currentTime = 0;
    var duration = 0;

    audioEl.addEventListener('timeupdate', function () {
      currentTime = audioEl.currentTime || 0;
      duration = Number.isFinite(audioEl.duration) ? audioEl.duration : 0;
      onStateChange(getSnapshot());
    });

    audioEl.addEventListener('loadedmetadata', function () {
      duration = Number.isFinite(audioEl.duration) ? audioEl.duration : 0;
      onStateChange(getSnapshot());
    });

    audioEl.addEventListener('ended', function () {
      isPlaying = false;
      playingMediaId = null;
      currentTime = 0;
      onStateChange(getSnapshot());
    });

    audioEl.addEventListener('pause', function () {
      isPlaying = false;
      onStateChange(getSnapshot());
    });

    function getSnapshot() {
      return {
        playingMediaId: playingMediaId,
        isPlaying: isPlaying,
        currentTime: currentTime,
        duration: duration
      };
    }

    function playUrl(mediaId, src) {
      if (!src) return;
      if (playingMediaId === mediaId && !audioEl.paused) {
        audioEl.pause();
        isPlaying = false;
        onStateChange(getSnapshot());
        return;
      }
      if (playingMediaId !== mediaId || audioEl.src !== src) {
        audioEl.src = src;
        currentTime = 0;
      }
      playingMediaId = mediaId;
      audioEl.play().then(function () {
        isPlaying = true;
        onStateChange(getSnapshot());
      }).catch(function () {
        isPlaying = false;
        onStateChange(getSnapshot());
      });
    }

    function seek(seconds) {
      if (!audioEl.src) return;
      audioEl.currentTime = Math.max(0, seconds);
      currentTime = audioEl.currentTime;
      onStateChange(getSnapshot());
    }

    function stop() {
      audioEl.pause();
      try { audioEl.currentTime = 0; } catch (_) {}
      isPlaying = false;
      playingMediaId = null;
      currentTime = 0;
      onStateChange(getSnapshot());
    }

    return {
      playUrl: playUrl,
      seek: seek,
      stop: stop,
      getSnapshot: getSnapshot
    };
  }

  ElAshraf.createAtmosphereAudio = createAtmosphereAudio;
  ElAshraf.createCustomAudioController = createCustomAudioController;
})(window);
