(function () {
  const params = new URLSearchParams(window.location.search);
  const filterSbd = document.getElementById('filterSbd');
  const tbody = document.getElementById('historyTableBody');

  if (params.get('sbd')) {
    filterSbd.value = params.get('sbd');
  }

  function formatDateTime(iso) {
    if (!iso) return '-';
    try {
      return new Date(iso).toLocaleString('vi-VN');
    } catch {
      return iso;
    }
  }

  async function loadHistory(sbd) {
    tbody.innerHTML = '<tr><td colspan="10" style="text-align:center;">Đang tải dữ liệu...</td></tr>';
    const url = sbd ? `/api/exams/history?sbd=${encodeURIComponent(sbd)}` : '/api/exams/history';
    try {
      const resp = await fetch(url);
      if (!resp.ok) throw new Error('Load failed');
      const items = await resp.json();

      if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="10" style="text-align:center;">Chưa có bài thi nào được lưu.</td></tr>';
        return;
      }

      tbody.innerHTML = '';
      items.forEach(item => {
        const tr = document.createElement('tr');
        const isDone = item.status !== 'IN_PROGRESS';
        const scoreText = isDone && item.correctCount != null
          ? `${item.correctCount}/${item.totalQuestions}`
          : 'Đang làm';
        const critText = isDone && item.criticalWrongCount != null
          ? item.criticalWrongCount
          : '-';

        let verdictHtml = '<span style="color:#0055aa;font-weight:bold;">Chưa nộp</span>';
        if (isDone && item.passed === true) {
          verdictHtml = '<span style="color:#007a00;font-weight:bold;">ĐẠT</span>';
        } else if (isDone && item.passed === false) {
          verdictHtml = '<span style="color:#cc0000;font-weight:bold;">KHÔNG ĐẠT</span>';
        }

        const actionHref = isDone
          ? `/result.html?attemptId=${item.attemptId}`
          : `/exam.html?attemptId=${item.attemptId}`;
        const actionLabel = isDone ? 'Xem chi tiết' : 'Làm tiếp';

        tr.innerHTML = `
          <td>#${item.attemptId}</td>
          <td><strong>${escapeHtml(item.sbd)}</strong></td>
          <td>${escapeHtml(item.fullName)}</td>
          <td>${escapeHtml(item.categoryCode)}</td>
          <td>${escapeHtml(item.examTitle)}</td>
          <td>${formatDateTime(item.submittedAt || item.startedAt)}</td>
          <td><strong>${scoreText}</strong></td>
          <td>${critText}</td>
          <td>${verdictHtml}</td>
          <td><a class="peach-btn" style="padding:3px 9px;font-size:12px;" href="${actionHref}">${actionLabel}</a></td>
        `;
        tbody.appendChild(tr);
      });
    } catch (e) {
      tbody.innerHTML = '<tr><td colspan="10" style="text-align:center;color:#c00;">Lỗi tải lịch sử bài thi.</td></tr>';
    }
  }

  function escapeHtml(str) {
    return String(str || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;');
  }

  document.getElementById('btnFilterHistory').addEventListener('click', () => {
    loadHistory(filterSbd.value.trim());
  });

  document.getElementById('btnShowAllHistory').addEventListener('click', () => {
    filterSbd.value = '';
    loadHistory('');
  });

  document.getElementById('btnHistoryClose').addEventListener('click', () => {
    window.location.href = '/';
  });

  loadHistory(filterSbd.value.trim());
})();
