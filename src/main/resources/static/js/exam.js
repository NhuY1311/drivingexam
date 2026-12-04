(function () {
  const params = new URLSearchParams(window.location.search);
  const attemptId = params.get('attemptId');

  if (!attemptId) {
    window.location.href = '/';
    return;
  }

  const questionText = document.getElementById('questionText');
  const questionImageWrap = document.getElementById('questionImageWrap');
  const questionImage = document.getElementById('questionImage');
  const answersContainer = document.getElementById('answersContainer');
  const progressFill = document.getElementById('progressFill');
  const progressLabel = document.getElementById('progressLabel');
  const timerDisplay = document.getElementById('timerDisplay');
  const matrixColLeft = document.getElementById('matrixColLeft');
  const matrixColRight = document.getElementById('matrixColRight');

  const candSbd = document.getElementById('candSbd');
  const candCat = document.getElementById('candCat');
  const candName = document.getElementById('candName');
  const candIdNum = document.getElementById('candIdNum');

  const confirmModal = document.getElementById('confirmModal');
  const confirmModalText = document.getElementById('confirmModalText');

  const resultModal = document.getElementById('resultModal');
  const resultModalCategoryBanner = document.getElementById('resultModalCategoryBanner');
  const resultModalVerdict = document.getElementById('resultModalVerdict');
  const resultModalCandidate = document.getElementById('resultModalCandidate');
  const resultModalTime = document.getElementById('resultModalTime');
  const resultModalScore = document.getElementById('resultModalScore');
  const resultModalCatCode = document.getElementById('resultModalCatCode');
  const resultModalPassRule = document.getElementById('resultModalPassRule');
  const resultModalWrong = document.getElementById('resultModalWrong');
  const resultModalUnanswered = document.getElementById('resultModalUnanswered');
  const resultModalAlert = document.getElementById('resultModalAlert');
  const confettiCanvas = document.getElementById('confettiCanvas');

  let session = null;
  let lastResult = null;
  let currentOrder = 1;
  let remainingSeconds = 1140;
  let timerInterval = null;
  let submitting = false;
  let confettiFrameId = null;

  function formatMMSS(sec) {
    const s = Math.max(0, Math.floor(sec));
    const mm = String(Math.floor(s / 60)).padStart(2, '0');
    const ss = String(s % 60).padStart(2, '0');
    return `${mm}:${ss}`;
  }

  function updateTimerUI() {
    timerDisplay.textContent = formatMMSS(remainingSeconds);
    const total = session ? session.durationSeconds : 1140;
    const pct = total > 0 ? Math.max(0, Math.min(100, Math.round((remainingSeconds / total) * 100))) : 0;
    progressFill.style.width = `${pct}%`;
    progressLabel.textContent = `${pct}%`;
  }

  function resizeConfettiCanvas() {
    if (!confettiCanvas) return;
    confettiCanvas.width = window.innerWidth;
    confettiCanvas.height = window.innerHeight;
  }

  window.addEventListener('resize', resizeConfettiCanvas);

  function startConfetti(durationMs) {
    if (!confettiCanvas) return;
    const ctx = confettiCanvas.getContext('2d');
    if (!ctx) return;

    if (confettiFrameId) {
      cancelAnimationFrame(confettiFrameId);
      confettiFrameId = null;
    }

    resizeConfettiCanvas();
    confettiCanvas.style.display = 'block';

    const colors = ['#ff3b30', '#ffcc00', '#34c759', '#007aff', '#ff9500', '#af52de', '#ff2d55'];
    const pieceCount = 150;
    const pieces = [];
    for (let i = 0; i < pieceCount; i++) {
      pieces.push({
        x: Math.random() * confettiCanvas.width,
        y: Math.random() * -confettiCanvas.height,
        w: 6 + Math.random() * 7,
        h: 8 + Math.random() * 9,
        vx: (Math.random() - 0.5) * 2.6,
        vy: 2.5 + Math.random() * 3.8,
        angle: Math.random() * Math.PI * 2,
        spin: (Math.random() - 0.5) * 0.16,
        swayPhase: Math.random() * Math.PI * 2,
        color: colors[i % colors.length]
      });
    }

    const startTime = performance.now();
    const totalDuration = durationMs || 3500;

    function drawFrame(now) {
      const elapsed = now - startTime;
      const w = confettiCanvas.width;
      const h = confettiCanvas.height;
      ctx.clearRect(0, 0, w, h);

      if (elapsed >= totalDuration) {
        confettiCanvas.style.display = 'none';
        confettiFrameId = null;
        return;
      }

      // Fade smoothly in the final 600ms
      const alpha = elapsed > totalDuration - 600
        ? Math.max(0, (totalDuration - elapsed) / 600)
        : 1;
      ctx.globalAlpha = alpha;

      for (let i = 0; i < pieces.length; i++) {
        const p = pieces[i];
        p.swayPhase += 0.06;
        p.x += p.vx + Math.sin(p.swayPhase) * 0.8;
        p.y += p.vy;
        p.angle += p.spin;

        // Only recycle particles during the first 65% of duration so they finish cleanly
        if (p.y > h + 20 && elapsed < totalDuration * 0.65) {
          p.y = -15;
          p.x = Math.random() * w;
        }

        ctx.save();
        ctx.translate(p.x, p.y);
        ctx.rotate(p.angle);
        ctx.fillStyle = p.color;
        ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h);
        ctx.restore();
      }

      ctx.globalAlpha = 1;
      confettiFrameId = requestAnimationFrame(drawFrame);
    }

    confettiFrameId = requestAnimationFrame(drawFrame);
  }

  function showResultModal(result) {
    lastResult = result;
    resultModalCategoryBanner.textContent = `HẠNG GPLX: ${result.categoryCode} — ${result.examTitle}`;
    resultModalCandidate.textContent = `${result.fullName} (${result.sbd})`;
    resultModalTime.textContent = formatMMSS(result.timeSpentSeconds);
    resultModalScore.textContent = `${result.correctCount}/${result.totalQuestions}`;
    resultModalScore.style.color = result.passed ? '#007a00' : '#cc0000';
    resultModalCatCode.textContent = result.categoryCode;
    resultModalPassRule.textContent = `≥ ${result.passScore}/${result.totalQuestions} (0 điểm liệt)`;
    resultModalWrong.textContent = result.wrongCount;
    resultModalUnanswered.textContent = result.unansweredCount;

    if (result.passed) {
      resultModalVerdict.className = 'verdict-badge verdict-pass';
      resultModalVerdict.textContent = `ĐẠT (${result.correctCount}/${result.totalQuestions})`;
      resultModalAlert.className = 'result-critical-ok';
      resultModalAlert.textContent = 'Không sai câu điểm liệt nào. Chúc mừng bạn đã vượt qua bài thi!';
    } else {
      resultModalVerdict.className = 'verdict-badge verdict-fail';
      resultModalVerdict.textContent = `KHÔNG ĐẠT (${result.correctCount}/${result.totalQuestions})`;
      resultModalAlert.className = 'result-critical-warning';
      if (result.criticalWrongCount > 0) {
        resultModalAlert.textContent =
          `CẢNH BÁO CÂU ĐIỂM LIỆT: Bạn đã sai hoặc bỏ trống ${result.criticalWrongCount} câu điểm liệt! ${result.failReason || ''}`;
      } else {
        resultModalAlert.textContent =
          result.failReason || `Chưa đạt mức điểm tối thiểu (${result.passScore}/${result.totalQuestions}).`;
      }
    }

    resultModal.classList.add('open');

    // Trigger confetti ONLY when exam result is PASSED
    if (result.passed) {
      startConfetti(3500);
    }
  }

  function renderMatrix() {
    matrixColLeft.innerHTML = '';
    matrixColRight.innerHTML = '';
    if (!session) return;

    const total = session.questions.length;
    const splitAt = Math.ceil(total / 2);

    session.questions.forEach((q, idx) => {
      const cell = document.createElement('div');
      cell.className = 'q-cell';
      if (q.selectedOptionOrder != null) {
        cell.classList.add('answered');
      }
      if (q.questionOrder === currentOrder) {
        cell.classList.add('current');
      }

      const numSpan = document.createElement('span');
      numSpan.className = 'q-num';
      numSpan.textContent = q.questionOrder;
      cell.appendChild(numSpan);

      const optsWrap = document.createElement('div');
      optsWrap.className = 'q-opts';

      q.options.forEach(opt => {
        const mini = document.createElement('div');
        mini.className = 'q-opt-mini';
        mini.title = `Câu ${q.questionOrder} - Đáp án ${opt.optionOrder}`;

        const optNum = document.createElement('span');
        optNum.className = 'q-opt-num';
        optNum.textContent = opt.optionOrder;

        const box = document.createElement('span');
        box.className = 'q-opt-box';
        if (q.selectedOptionOrder === opt.optionOrder) {
          box.classList.add('checked');
          box.textContent = '✓';
        }

        mini.addEventListener('click', (e) => {
          e.stopPropagation();
          currentOrder = q.questionOrder;
          selectAnswer(q.questionOrder, opt.optionOrder);
        });

        mini.appendChild(optNum);
        mini.appendChild(box);
        optsWrap.appendChild(mini);
      });

      cell.appendChild(optsWrap);
      cell.addEventListener('click', () => {
        currentOrder = q.questionOrder;
        renderCurrentQuestion();
        renderMatrix();
      });

      if (idx < splitAt) {
        matrixColLeft.appendChild(cell);
      } else {
        matrixColRight.appendChild(cell);
      }
    });
  }

  function renderCurrentQuestion() {
    if (!session) return;
    const q = session.questions.find(item => item.questionOrder === currentOrder) || session.questions[0];
    if (!q) return;
    currentOrder = q.questionOrder;

    questionText.textContent = q.content;

    if (q.imageUrl) {
      questionImage.src = q.imageUrl;
      questionImageWrap.style.display = 'flex';
    } else {
      questionImage.src = '';
      questionImageWrap.style.display = 'none';
    }

    const useSingleCol = q.options.some(o => o.content.length > 48);
    answersContainer.className = useSingleCol ? 'answers-grid single-col' : 'answers-grid';
    answersContainer.innerHTML = '';

    const totalLen = q.content.length + q.options.reduce((sum, o) => sum + o.content.length, 0);
    questionText.style.fontSize = totalLen > 450 ? '20px' : '24px';

    q.options.forEach(opt => {
      const div = document.createElement('div');
      div.className = 'answer-item';
      if (totalLen > 450) {
        div.style.fontSize = '17px';
      }
      if (q.selectedOptionOrder === opt.optionOrder) {
        div.classList.add('selected');
      }
      div.textContent = `${opt.optionOrder}- ${opt.content}`;
      div.addEventListener('click', () => {
        selectAnswer(q.questionOrder, opt.optionOrder);
      });
      answersContainer.appendChild(div);
    });
  }

  async function selectAnswer(questionOrder, optionOrder) {
    if (!session || submitting) return;
    const q = session.questions.find(item => item.questionOrder === questionOrder);
    if (!q) return;

    const nextValue = (q.selectedOptionOrder === optionOrder) ? null : optionOrder;
    q.selectedOptionOrder = nextValue;
    renderCurrentQuestion();
    renderMatrix();

    try {
      await fetch(`/api/exams/${attemptId}/answer`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          questionOrder,
          selectedOptionOrder: nextValue
        })
      });
    } catch (e) {
      // Non-fatal transient error; state remains visible in UI
    }
  }

  async function submitExam(expired) {
    if (submitting) return;
    submitting = true;
    if (timerInterval) clearInterval(timerInterval);

    try {
      const resp = await fetch(`/api/exams/${attemptId}/submit?expired=${expired ? 'true' : 'false'}`, {
        method: 'POST'
      });
      if (resp.ok) {
        const result = await resp.json();
        showResultModal(result);
      } else {
        submitting = false;
        alert('Có lỗi khi nộp bài thi. Vui lòng thử lại.');
      }
    } catch (e) {
      submitting = false;
      alert('Mất kết nối máy chủ khi nộp bài.');
    }
  }

  function openFinishConfirm() {
    if (!session || submitting) return;
    const answered = session.questions.filter(q => q.selectedOptionOrder != null).length;
    const total = session.questions.length;
    const unanswered = total - answered;
    confirmModalText.innerHTML =
      `Bạn đã trả lời <strong>${answered}/${total}</strong> câu hỏi.` +
      (unanswered > 0 ? `<br>Còn <strong style="color:#c80000;">${unanswered}</strong> câu chưa trả lời.` : '') +
      `<br><br>Bạn có chắc chắn muốn kết thúc bài thi không?`;
    confirmModal.classList.add('open');
  }

  document.getElementById('btnFinishExam').addEventListener('click', openFinishConfirm);
  document.getElementById('btnCancelSubmit').addEventListener('click', () => confirmModal.classList.remove('open'));
  document.getElementById('btnModalClose').addEventListener('click', () => confirmModal.classList.remove('open'));
  document.getElementById('btnConfirmSubmit').addEventListener('click', () => {
    confirmModal.classList.remove('open');
    submitExam(false);
  });

  document.getElementById('btnViewDetailResult').addEventListener('click', () => {
    window.location.href = `/result.html?attemptId=${attemptId}`;
  });
  document.getElementById('btnBackHome').addEventListener('click', () => {
    window.location.href = '/';
  });
  document.getElementById('btnResultModalClose').addEventListener('click', () => {
    window.location.href = '/';
  });
  document.getElementById('btnRetryExam').addEventListener('click', async () => {
    const sbd = lastResult ? lastResult.sbd : (session ? session.sbd : '1');
    const categoryCode = lastResult ? lastResult.categoryCode : (session ? session.categoryCode : 'A1');
    const resp = await fetch('/api/exams/start', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ sbd, categoryCode, examSetCode: 'RANDOM' })
    });
    if (resp.ok) {
      const nextSession = await resp.json();
      window.location.href = `/exam.html?attemptId=${nextSession.attemptId}`;
    }
  });

  // Keyboard navigation matching classic exam software (1-4 and arrows)
  document.addEventListener('keydown', (e) => {
    if (!session || submitting || confirmModal.classList.contains('open') || resultModal.classList.contains('open')) {
      return;
    }
    const total = session.questions.length;
    if (e.key === 'ArrowDown') {
      e.preventDefault();
      currentOrder = currentOrder < total ? currentOrder + 1 : 1;
      renderCurrentQuestion();
      renderMatrix();
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      currentOrder = currentOrder > 1 ? currentOrder - 1 : total;
      renderCurrentQuestion();
      renderMatrix();
    } else if (e.key === 'ArrowRight') {
      e.preventDefault();
      const splitAt = Math.ceil(total / 2);
      if (currentOrder + splitAt <= total) {
        currentOrder += splitAt;
      } else if (currentOrder < total) {
        currentOrder++;
      }
      renderCurrentQuestion();
      renderMatrix();
    } else if (e.key === 'ArrowLeft') {
      e.preventDefault();
      const splitAt = Math.ceil(total / 2);
      if (currentOrder - splitAt >= 1) {
        currentOrder -= splitAt;
      } else if (currentOrder > 1) {
        currentOrder--;
      }
      renderCurrentQuestion();
      renderMatrix();
    } else if (['1', '2', '3', '4'].includes(e.key)) {
      const optNum = parseInt(e.key, 10);
      const q = session.questions.find(item => item.questionOrder === currentOrder);
      if (q && q.options.some(o => o.optionOrder === optNum)) {
        selectAnswer(currentOrder, optNum);
      }
    }
  });

  async function init() {
    try {
      const resp = await fetch(`/api/exams/${attemptId}`);
      if (!resp.ok) {
        window.location.href = '/';
        return;
      }
      session = await resp.json();

      if (session.status !== 'IN_PROGRESS') {
        window.location.href = `/result.html?attemptId=${attemptId}`;
        return;
      }

      candSbd.textContent = session.sbd;
      candCat.textContent = session.categoryCode;
      candName.textContent = session.fullName;
      candIdNum.textContent = session.idNumber || '';

      remainingSeconds = session.remainingSeconds;
      updateTimerUI();
      renderCurrentQuestion();
      renderMatrix();

      timerInterval = setInterval(() => {
        remainingSeconds--;
        updateTimerUI();
        if (remainingSeconds <= 0) {
          clearInterval(timerInterval);
          submitExam(true);
        }
      }, 1000);
    } catch (e) {
      questionText.textContent = 'Không thể tải dữ liệu bài thi.';
    }
  }

  init();
})();
