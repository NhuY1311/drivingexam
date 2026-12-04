(function () {
  const selectUnit = document.getElementById('selectUnit');
  const selectCourse = document.getElementById('selectCourse');
  const inputSbd = document.getElementById('inputSbd');
  const selectCategory = document.getElementById('selectCategory');
  const orangeBannerText = document.getElementById('orangeBannerText');

  const infoCategory = document.getElementById('infoCategory');
  const infoFullName = document.getElementById('infoFullName');
  const infoBirthDate = document.getElementById('infoBirthDate');
  const infoIdNumber = document.getElementById('infoIdNumber');
  const infoAddress = document.getElementById('infoAddress');
  const infoCategoryDesc = document.getElementById('infoCategoryDesc');

  const newCandidatePanel = document.getElementById('newCandidatePanel');
  const editFullName = document.getElementById('editFullName');
  const editBirthDate = document.getElementById('editBirthDate');
  const editIdNumber = document.getElementById('editIdNumber');
  const editAddress = document.getElementById('editAddress');
  const homeStatusMsg = document.getElementById('homeStatusMsg');

  let currentCandidate = null;
  let categoriesMap = {
    A1: {
      code: 'A1',
      questionCount: 25,
      passScore: 21,
      description: 'Cấp cho người lái xe mô tô hai bánh có dung tích xi-lanh đến 125 cm³ hoặc có công suất động cơ điện đến 11 kW.'
    },
    A: {
      code: 'A',
      questionCount: 25,
      passScore: 23,
      description: 'Cấp cho người lái xe mô tô hai bánh có dung tích xi-lanh trên 125 cm³ hoặc có công suất động cơ điện trên 11 kW (bao gồm cả các xe phân khối lớn trên 175 cm³ trước đây và được điều khiển cả xe thuộc hạng A1).'
    },
    B1: {
      code: 'B1',
      questionCount: 25,
      passScore: 21,
      description: 'Cấp cho người lái xe mô tô ba bánh và các loại xe quy định cho giấy phép lái xe hạng A1.'
    },
    B: {
      code: 'B',
      questionCount: 30,
      passScore: 27,
      description: 'Cấp cho người lái xe ô tô chở người đến 08 chỗ (không kể chỗ của người lái xe), ô tô tải đến 3.500 kg.'
    }
  };

  function setStatus(msg, isError) {
    homeStatusMsg.style.color = isError ? '#b00000' : '#006600';
    homeStatusMsg.textContent = msg || '';
  }

  function updateCategoryBanner() {
    const cat = selectCategory.value || 'A1';
    const prefix = cat === 'B' ? 'Ô TÔ' : 'MOTO';
    orangeBannerText.innerHTML = `TỰ LUYỆN SÁT HẠCH LÝ THUYẾT &nbsp;${prefix} =&gt; ĐỀ THI HẠNG: ${cat}`;
    infoCategory.textContent = cat;
    const meta = categoriesMap[cat];
    if (meta && infoCategoryDesc) {
      const mins = Math.round((meta.durationSeconds || 1140) / 60);
      infoCategoryDesc.textContent = `${meta.description} (Thi ${meta.questionCount} câu / ${mins} phút — Đạt ≥ ${meta.passScore}/${meta.questionCount}, 0 điểm liệt)`;
    }
  }

  function renderCandidate(c) {
    currentCandidate = c;
    infoFullName.textContent = c.fullName || '';
    infoBirthDate.textContent = c.birthDate || '';
    infoIdNumber.textContent = c.idNumber || '';
    infoAddress.textContent = c.address || '';
    if (c.trainingUnit) {
      for (const opt of selectUnit.options) {
        if (opt.value === c.trainingUnit) {
          selectUnit.value = c.trainingUnit;
          break;
        }
      }
    }
    if (c.defaultCategoryCode && categoriesMap[c.defaultCategoryCode]) {
      selectCategory.value = c.defaultCategoryCode;
      updateCategoryBanner();
    }
    newCandidatePanel.classList.remove('open');
  }

  async function loadCategories() {
    try {
      const resp = await fetch('/api/categories');
      if (!resp.ok) return;
      const list = await resp.json();
      list.forEach(c => {
        categoriesMap[c.code] = c;
      });
      updateCategoryBanner();
    } catch (e) {
      // keep fallback metadata
    }
  }

  async function loadExamSets() {
    try {
      const resp = await fetch('/api/exam-sets?category=A1');
      if (!resp.ok) return;
      const sets = await resp.json();
      while (selectCourse.options.length > 3) {
        selectCourse.remove(3);
      }
      sets.forEach(s => {
        const opt = document.createElement('option');
        opt.value = s.code;
        opt.textContent = s.name;
        selectCourse.appendChild(opt);
      });
    } catch (e) {
      // Ignore network hiccup on initial load
    }
  }

  async function checkCandidate(sbdValue, silentIfMissing) {
    const sbd = (sbdValue || inputSbd.value || '').trim();
    if (!sbd) {
      setStatus('Vui lòng nhập Số báo danh.', true);
      inputSbd.focus();
      return;
    }
    setStatus('');
    try {
      const resp = await fetch(`/api/candidates/${encodeURIComponent(sbd)}`);
      if (resp.ok) {
        const data = await resp.json();
        renderCandidate(data);
        if (!silentIfMissing) {
          setStatus(`Đã tải thông tin thí sinh SBD ${data.sbd}.`, false);
        }
      } else if (resp.status === 404) {
        currentCandidate = null;
        infoFullName.textContent = `THÍ SINH SBD ${sbd}`;
        infoBirthDate.textContent = '01/01/2000';
        infoIdNumber.textContent = `09000000000${sbd}`;
        infoAddress.textContent = 'VIỆT NAM';
        if (!silentIfMissing) {
          editFullName.value = `THÍ SINH SBD ${sbd}`;
          editIdNumber.value = `09000000000${sbd}`;
          newCandidatePanel.classList.add('open');
          setStatus(`Chưa có SBD ${sbd} trong hệ thống. Bạn có thể nhập thông tin hoặc bấm Vào Ôn luyện ngay.`, true);
        }
      }
    } catch (err) {
      setStatus('Không thể kết nối máy chủ.', true);
    }
  }

  document.getElementById('btnCheckInfo').addEventListener('click', () => {
    checkCandidate(inputSbd.value, false);
  });

  inputSbd.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      checkCandidate(inputSbd.value, false);
    }
  });

  selectCategory.addEventListener('change', updateCategoryBanner);

  document.querySelectorAll('#presetHintList li').forEach(li => {
    li.addEventListener('click', () => {
      const sbd = li.getAttribute('data-sbd');
      const cat = li.getAttribute('data-cat');
      inputSbd.value = sbd;
      selectCategory.value = cat;
      updateCategoryBanner();
      checkCandidate(sbd, true);
    });
  });

  document.getElementById('btnSaveCandidate').addEventListener('click', async () => {
    const sbd = inputSbd.value.trim();
    if (!sbd) return;
    const payload = {
      sbd,
      fullName: editFullName.value.trim() || `THÍ SINH SBD ${sbd}`,
      birthDate: editBirthDate.value.trim() || '01/01/2000',
      idNumber: editIdNumber.value.trim() || `09000000000${sbd}`,
      address: editAddress.value.trim() || 'VIỆT NAM',
      trainingUnit: selectUnit.value,
      defaultCategoryCode: selectCategory.value
    };
    const resp = await fetch('/api/candidates', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    if (resp.ok) {
      const saved = await resp.json();
      renderCandidate(saved);
      setStatus('Đã lưu thông tin thí sinh vào cơ sở dữ liệu.', false);
    } else {
      setStatus('Không thể lưu thông tin thí sinh.', true);
    }
  });

  document.getElementById('btnCancelEdit').addEventListener('click', () => {
    newCandidatePanel.classList.remove('open');
  });

  document.getElementById('btnStartExam').addEventListener('click', async () => {
    const sbd = inputSbd.value.trim();
    if (!sbd) {
      setStatus('Vui lòng nhập Số báo danh trước khi vào ôn luyện.', true);
      inputSbd.focus();
      return;
    }

    const btn = document.getElementById('btnStartExam');
    btn.disabled = true;
    setStatus('Đang tạo đề thi...', false);

    try {
      const payload = {
        sbd,
        fullName: currentCandidate ? currentCandidate.fullName : infoFullName.textContent,
        birthDate: currentCandidate ? currentCandidate.birthDate : infoBirthDate.textContent,
        idNumber: currentCandidate ? currentCandidate.idNumber : infoIdNumber.textContent,
        address: currentCandidate ? currentCandidate.address : infoAddress.textContent,
        trainingUnit: selectUnit.value,
        categoryCode: selectCategory.value,
        examSetCode: selectCourse.value
      };

      const resp = await fetch('/api/exams/start', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });

      if (!resp.ok) {
        setStatus('Lỗi khi khởi tạo bài thi. Vui lòng thử lại.', true);
        btn.disabled = false;
        return;
      }

      const session = await resp.json();
      window.location.href = `/exam.html?attemptId=${session.attemptId}`;
    } catch (err) {
      setStatus('Không thể kết nối máy chủ.', true);
      btn.disabled = false;
    }
  });

  document.getElementById('btnReviewHistory').addEventListener('click', () => {
    const sbd = inputSbd.value.trim();
    const q = sbd ? `?sbd=${encodeURIComponent(sbd)}` : '';
    window.location.href = `/history.html${q}`;
  });

  function resetForm() {
    inputSbd.value = '1';
    selectCategory.value = 'A1';
    selectCourse.value = 'RANDOM';
    selectUnit.selectedIndex = 0;
    updateCategoryBanner();
    newCandidatePanel.classList.remove('open');
    checkCandidate('1', true);
    setStatus('');
  }

  document.getElementById('btnCancelForm').addEventListener('click', resetForm);
  document.getElementById('btnWindowClose').addEventListener('click', resetForm);

  // Initial load
  loadCategories();
  loadExamSets();
  checkCandidate('1', true);
})();
