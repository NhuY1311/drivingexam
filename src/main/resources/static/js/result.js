(function () {
  const params = new URLSearchParams(window.location.search);
  const attemptId = params.get('attemptId');

  if (!attemptId) {
    window.location.href = '/';
    return;
  }

  let resultData = null;
  let currentFilter = 'all';

  function formatDuration(sec) {
    const s = Math.max(0, sec || 0);
    const mm = String(Math.floor(s / 60)).padStart(2, '0');
    const ss = String(s % 60).padStart(2, '0');
    return `${mm}:${ss}`;
  }

  function renderQuestions() {
    const container = document.getElementById('reviewListContainer');
    container.innerHTML = '';
    if (!resultData) return;

    const filtered = resultData.questions.filter(q => {
      if (currentFilter === 'wrong') return !q.isCorrect;
      if (currentFilter === 'correct') return q.isCorrect;
      if (currentFilter === 'critical') return q.critical;
      return true;
    });

    if (filtered.length === 0) {
      container.innerHTML = '<div class="classic-panel">Không có câu hỏi nào trong mục này.</div>';
      return;
    }

    filtered.forEach(q => {
      const card = document.createElement('div');
      card.className = `review-card ${q.isCorrect ? 'is-right' : 'is-wrong'}`;

      const head = document.createElement('div');
      head.className = 'review-q-head';

      const leftHead = document.createElement('div');
      leftHead.innerHTML = `<strong style="color:#a80000;font-size:15.5px;">Câu ${q.questionOrder}: ${escapeHtml(q.content)}</strong>`;
      if (q.critical) {
        leftHead.innerHTML += ` <span class="tag-critical">CÂU ĐIỂM LIỆT</span>`;
      }

      const rightHead = document.createElement('div');
      if (q.isCorrect) {
        rightHead.innerHTML = '<span class="tag-right">✓ ĐÚNG</span>';
      } else if (q.selectedOptionOrder == null) {
        rightHead.innerHTML = '<span class="tag-wrong">✗ CHƯA TRẢ LỜI</span>';
      } else {
        rightHead.innerHTML = '<span class="tag-wrong">✗ SAI</span>';
      }

      head.appendChild(leftHead);
      head.appendChild(rightHead);
      card.appendChild(head);

      if (q.imageUrl) {
        const imgDiv = document.createElement('div');
        imgDiv.style.margin = '8px 0';
        imgDiv.innerHTML = `<img src="${q.imageUrl}" alt="Hình minh họa" style="max-height:170px;border:1px solid #ddd;padding:4px;background:#fff;">`;
        card.appendChild(imgDiv);
      }

      q.options.forEach(opt => {
        const optDiv = document.createElement('div');
        optDiv.className = 'review-opt';
        const isCorrectOpt = opt.optionOrder === q.correctOptionOrder;
        const isUserSelected = opt.optionOrder === q.selectedOptionOrder;

        if (isCorrectOpt) {
          optDiv.classList.add('opt-correct');
        } else if (isUserSelected && !isCorrectOpt) {
          optDiv.classList.add('opt-user-wrong');
        }

        let badge = '';
        if (isCorrectOpt) badge += ' [Đáp án đúng]';
        if (isUserSelected) badge += ' [Bạn chọn]';

        optDiv.textContent = `${opt.optionOrder}- ${opt.content}${badge}`;
        card.appendChild(optDiv);
      });

      if (q.explanation) {
        const exp = document.createElement('div');
        exp.className = 'explanation-box';
        exp.innerHTML = `<strong>Giải thích:</strong> ${escapeHtml(q.explanation)}`;
        card.appendChild(exp);
      }

      container.appendChild(card);
    });
  }

  function escapeHtml(str) {
    return String(str || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  document.querySelectorAll('.filter-tab').forEach(btn => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.filter-tab').forEach(b => b.classList.remove('active'));
      btn.classList.add('active');
      currentFilter = btn.getAttribute('data-filter');
      renderQuestions();
    });
  });

  document.getElementById('btnCloseToHome').addEventListener('click', () => {
    window.location.href = '/';
  });

  document.getElementById('btnRetryNew').addEventListener('click', async () => {
    if (!resultData) {
      window.location.href = '/';
      return;
    }
    const resp = await fetch('/api/exams/start', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        sbd: resultData.sbd,
        categoryCode: resultData.categoryCode,
        examSetCode: 'RANDOM'
      })
    });
    if (resp.ok) {
      const s = await resp.json();
      window.location.href = `/exam.html?attemptId=${s.attemptId}`;
    }
  });

  async function init() {
    try {
      const resp = await fetch(`/api/exams/${attemptId}/result`);
      if (!resp.ok) {
        window.location.href = '/';
        return;
      }
      resultData = await resp.json();

      document.getElementById('resultOrangeBanner').innerHTML =
        `KẾT QUẢ BÀI THI SÁT HẠCH LÝ THUYẾT =&gt; HẠNG: ${resultData.categoryCode}`;
      document.getElementById('resSbd').textContent = resultData.sbd;
      document.getElementById('resCategory').textContent = resultData.categoryCode;
      document.getElementById('resFullName').textContent = resultData.fullName;
      document.getElementById('resBirthDate').textContent = resultData.birthDate || '-';
      document.getElementById('resIdNumber').textContent = resultData.idNumber || '-';
      document.getElementById('resExamTitle').textContent = resultData.examTitle;

      document.getElementById('resCorrect').textContent = `${resultData.correctCount}/${resultData.totalQuestions}`;
      document.getElementById('resWrong').textContent = resultData.wrongCount;
      document.getElementById('resUnanswered').textContent = resultData.unansweredCount;
      document.getElementById('resCriticalWrong').textContent = resultData.criticalWrongCount;
      document.getElementById('resPassRule').textContent = `≥ ${resultData.passScore}/${resultData.totalQuestions} và 0 điểm liệt`;
      document.getElementById('resTimeSpent').textContent = formatDuration(resultData.timeSpentSeconds);

      const verdictBadge = document.getElementById('verdictBadge');
      if (resultData.passed) {
        verdictBadge.className = 'verdict-badge verdict-pass';
        verdictBadge.textContent = `KẾT QUẢ: ĐẠT (${resultData.correctCount}/${resultData.totalQuestions})`;
      } else {
        verdictBadge.className = 'verdict-badge verdict-fail';
        verdictBadge.textContent = `KẾT QUẢ: KHÔNG ĐẠT (${resultData.correctCount}/${resultData.totalQuestions})`;
      }

      document.getElementById('resFailReason').textContent = resultData.failReason || '';
      document.getElementById('btnGoHistory').href = `/history.html?sbd=${encodeURIComponent(resultData.sbd)}`;

      renderQuestions();
    } catch (e) {
      document.getElementById('verdictBadge').textContent = 'Không thể tải kết quả.';
    }
  }

  init();
})();
