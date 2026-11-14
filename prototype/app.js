// 하루정산 프로토타입 — 브라우저(localStorage)에만 저장하는 데모

const STORAGE_KEY = 'harujeongsan-proto-v1';

// 2026년 근로자 부담 4대보험 요율
const RATES = {
  pension: 0.0475,
  health: 0.03595,
  longTermCare: 0.1314, // 건강보험료 대비
  employment: 0.009,
};

const $ = (sel) => document.querySelector(sel);
const won = (n) => `${Math.round(n).toLocaleString('ko-KR')}원`;
const floor10 = (n) => Math.floor(n / 10) * 10;
const uid = () => Math.random().toString(36).slice(2, 9);
const todayStr = () => new Date().toISOString().slice(0, 10);
const thisMonth = () => new Date().toISOString().slice(0, 7);

// ---------- 상태 ----------
let state = load() || seed();

function load() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

function save() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // 저장이 막힌 환경에서도 화면은 동작하게 둔다
  }
}

function seed() {
  const month = thisMonth();
  const employees = [
    { id: 'e1', name: '이도윤', phone: '010-1111-2222', type: 'monthly', wage: 2600000, days: 5, hours: 8, joined: '2025-03-02', insured: true, contract: 'signed' },
    { id: 'e2', name: '김민지', phone: '010-3333-4444', type: 'hourly', wage: 11000, days: 3, hours: 6, joined: '2026-01-15', insured: false, contract: 'none' },
    { id: 'e3', name: '박서연', phone: '010-5555-6666', type: 'hourly', wage: 10000, days: 5, hours: 5, joined: '2026-06-01', insured: true, contract: 'sent' },
  ];
  const attendance = [];
  const lastDay = new Date().getDate(); // 오늘까지만 기록 생성
  for (let d = 1; d <= lastDay; d++) {
    const date = `${month}-${String(d).padStart(2, '0')}`;
    const dow = new Date(date).getDay();
    if (dow >= 1 && dow <= 5) {
      attendance.push({ id: uid(), empId: 'e1', date, in: '09:00', out: d % 6 === 0 ? '20:00' : '18:00', breakMin: 60 });
      attendance.push({ id: uid(), empId: 'e3', date, in: '13:00', out: '18:00', breakMin: 0 });
    }
    if (dow === 5 || dow === 6 || dow === 0) {
      attendance.push({ id: uid(), empId: 'e2', date, in: '17:00', out: '23:00', breakMin: 0 });
    }
  }
  return {
    settings: { bizName: '하루카페 (데모)', size: 'under5', minWage: 10320, payday: 10, registered: false },
    employees,
    attendance,
    payslipsSent: {},
  };
}

// ---------- 계산 ----------
function toMin(t) {
  const [h, m] = t.split(':').map(Number);
  return h * 60 + m;
}

// 하루 기록 → 근로·연장·야간 분
function dayMinutes(rec) {
  let start = toMin(rec.in);
  let end = toMin(rec.out);
  if (end <= start) end += 24 * 60; // 자정 넘김
  const worked = Math.max(0, end - start - (rec.breakMin || 0));
  const overtime = Math.max(0, worked - 8 * 60);
  let night = 0;
  for (let m = start; m < end; m++) {
    const h = Math.floor((m % 1440) / 60);
    if (h >= 22 || h < 6) night++;
  }
  // 휴게 시간을 야간에서 빼는 정교한 계산은 프로토타입에서 생략
  return { worked, overtime, night };
}

function weekKey(dateStr) {
  const d = new Date(dateStr);
  const day = (d.getDay() + 6) % 7; // 월요일 시작
  d.setDate(d.getDate() - day);
  return d.toISOString().slice(0, 10);
}

function hourlyRate(emp) {
  return emp.type === 'hourly' ? emp.wage : emp.wage / 209;
}

function approxIncomeTax(monthlyGross, monthlyInsurance, pension) {
  const annual = monthlyGross * 12;
  let earnedDeduction;
  if (annual <= 5_000_000) earnedDeduction = annual * 0.7;
  else if (annual <= 15_000_000) earnedDeduction = 3_500_000 + (annual - 5_000_000) * 0.4;
  else if (annual <= 45_000_000) earnedDeduction = 7_500_000 + (annual - 15_000_000) * 0.15;
  else earnedDeduction = 12_000_000 + (annual - 45_000_000) * 0.05;

  const base = annual - earnedDeduction - 1_500_000 - pension * 12 - (monthlyInsurance - pension) * 12;
  if (base <= 0) return 0;
  let tax;
  if (base <= 14_000_000) tax = base * 0.06;
  else if (base <= 50_000_000) tax = base * 0.15 - 1_260_000;
  else tax = base * 0.24 - 5_760_000;

  let credit = tax <= 1_300_000 ? tax * 0.55 : 715_000 + (tax - 1_300_000) * 0.3;
  const limit = annual <= 33_000_000 ? 740_000 : Math.max(660_000, 740_000 - (annual - 33_000_000) * 0.008);
  credit = Math.min(credit, limit) + 130_000; // 표준세액공제
  return Math.max(0, floor10((tax - credit) / 12));
}

function calcPayroll(emp, month) {
  const recs = state.attendance.filter((r) => r.empId === emp.id && r.date.startsWith(month));
  let workedMin = 0, overtimeMin = 0, nightMin = 0;
  const weekly = {};
  recs.forEach((r) => {
    const m = dayMinutes(r);
    workedMin += m.worked;
    overtimeMin += m.overtime;
    nightMin += m.night;
    const wk = weekKey(r.date);
    weekly[wk] = (weekly[wk] || 0) + m.worked;
  });
  const rate = hourlyRate(emp);
  const over5 = state.settings.size === 'over5';
  const workedH = workedMin / 60, overtimeH = overtimeMin / 60, nightH = nightMin / 60;

  let basePay, weeklyHolidayPay = 0, extraPay = 0;
  if (emp.type === 'hourly') {
    basePay = workedH * rate;
    // 주 15시간 이상이면 주휴수당 (주 40시간 한도)
    Object.values(weekly).forEach((min) => {
      const h = min / 60;
      if (h >= 15) weeklyHolidayPay += (Math.min(h, 40) / 40) * 8 * rate;
    });
    if (over5) extraPay = (overtimeH + nightH) * rate * 0.5;
  } else {
    basePay = emp.wage; // 월급에 주휴수당 포함
    extraPay = overtimeH * rate * (over5 ? 1.5 : 1) + (over5 ? nightH * rate * 0.5 : 0);
  }
  const gross = floor10(basePay + weeklyHolidayPay + extraPay);

  let pension = 0, health = 0, ltc = 0, employment = 0;
  if (emp.insured) {
    pension = floor10(gross * RATES.pension);
    health = floor10(gross * RATES.health);
    ltc = floor10(health * RATES.longTermCare);
    employment = floor10(gross * RATES.employment);
  }
  const insurance = pension + health + ltc + employment;
  const incomeTax = approxIncomeTax(gross, insurance, pension);
  const localTax = floor10(incomeTax * 0.1);
  const deductions = insurance + incomeTax + localTax;

  return {
    days: recs.length, workedH, overtimeH, nightH, rate,
    basePay: floor10(basePay), weeklyHolidayPay: floor10(weeklyHolidayPay), extraPay: floor10(extraPay),
    gross, pension, health, ltc, employment, incomeTax, localTax, deductions,
    net: gross - deductions,
  };
}

function minWageViolation(emp) {
  return hourlyRate(emp) < state.settings.minWage;
}

// ---------- 렌더링 ----------
function renderAll() {
  renderHeader();
  renderDashboard();
  renderEmployees();
  renderContracts();
  renderAttendance();
  renderPayroll();
  renderSettings();
  renderStaff();
}

function renderHeader() {
  $('#bizName').textContent = state.settings.bizName;
  $('#bizSizeBadge').textContent = state.settings.size === 'over5' ? '5인 이상' : '5인 미만';
}

function renderDashboard() {
  const month = thisMonth();
  $('#dashMonth').textContent = month;
  $('#statEmployees').textContent = state.employees.length;
  const labor = state.employees.reduce((s, e) => s + calcPayroll(e, month).gross, 0);
  $('#statLabor').textContent = won(labor);
  const unsigned = state.employees.filter((e) => e.contract !== 'signed');
  $('#statContracts').textContent = unsigned.length;
  const sent = Object.keys(state.payslipsSent[month] || {}).length;
  $('#statPayslips').textContent = `${sent} / ${state.employees.length}`;

  // 위험도: 법 위반 > 법적 의무 > 진행 중 > 일반 업무
  const todos = [];
  state.employees.forEach((e) => {
    if (minWageViolation(e)) todos.push({ level: 'violation', text: `${e.name}: 시급 ${won(hourlyRate(e))} — 2026년 최저임금(${won(state.settings.minWage)}) 미달`, law: '최저임금법 제6조', view: 'employees' });
    if (e.contract === 'none') todos.push({ level: 'duty', text: `${e.name} 근로계약서 미작성`, law: '근로기준법 제17조 · 서면 교부 의무', view: 'contracts' });
    const monthlyH = (e.days * e.hours * 52) / 12;
    if (!e.insured && monthlyH >= 60) todos.push({ level: 'duty', text: `${e.name}: 월 약 ${Math.round(monthlyH)}시간 근무 — 4대보험 가입 대상인지 확인`, law: '월 60시간 이상 시 가입 대상', view: 'employees' });
    if (e.contract === 'sent') todos.push({ level: 'pending', text: `${e.name} 근로계약서 서명 대기 중`, view: 'contracts' });
    if (!(state.payslipsSent[month] || {})[e.id]) todos.push({ level: 'task', text: `${e.name} ${month} 임금명세서 미발송`, law: '근로기준법 제48조②', view: 'payroll' });
  });
  const LEVELS = { violation: '법 위반', duty: '법적 의무', pending: '진행 중', task: '할 일' };
  const order = Object.keys(LEVELS);
  todos.sort((a, b) => order.indexOf(a.level) - order.indexOf(b.level));

  $('#todoSummary').innerHTML = order
    .map((lv) => [lv, todos.filter((t) => t.level === lv).length])
    .filter(([, n]) => n)
    .map(([lv, n]) => `<span class="lv ${lv}">${LEVELS[lv]} ${n}</span>`).join('');
  $('#todoList').innerHTML = todos.length
    ? todos.map((t) => `
      <li class="${t.level}">
        <span class="lv ${t.level}">${LEVELS[t.level]}</span>
        <div class="todo-body"><span>${t.text}</span>${t.law ? `<small>${t.law}</small>` : ''}</div>
        <button class="link" data-goto="${t.view}">바로가기</button>
      </li>`).join('')
    : '<li class="done">이번 달 할 일을 모두 끝냈어요 🎉</li>';

  // 오늘 출근 현황
  const today = todayStr();
  $('#todayLabel').textContent = today.slice(5).replace('-', '/');
  $('#todayAttendance').innerHTML = state.employees.map((e) => {
    const r = state.attendance.find((x) => x.empId === e.id && x.date === today);
    const status = !r ? '<span class="muted">기록 없음</span>'
      : !r.out ? `<span class="pill info">근무 중 · ${r.in}</span>`
      : `<span class="pill ok">퇴근 · ${r.in}~${r.out}</span>`;
    return `<li><span>${e.name}</span>${status}</li>`;
  }).join('');

  // 이번 달 일정 (급여일·신고 기한)
  const dDay = (day) => {
    const now = new Date();
    now.setHours(0, 0, 0, 0);
    const target = new Date(now.getFullYear(), now.getMonth(), day);
    if (target < now) target.setMonth(target.getMonth() + 1);
    const diff = Math.round((target - now) / 86400000);
    return { date: `${target.getMonth() + 1}/${target.getDate()}`, label: diff === 0 ? 'D-DAY' : `D-${diff}` };
  };
  const payday = dDay(Number($('#contractPayday').value) || 10);
  const tenth = dDay(10);
  $('#monthSchedule').innerHTML = [
    ['급여 지급 · 명세서 교부', payday],
    ['원천세 신고 · 납부', tenth],
    ['4대보험료 납부', tenth],
  ].map(([name, d]) => `<li><span>${name}<br><small class="muted">${d.date}</small></span><span class="dday ${d.label === 'D-DAY' || Number(d.label.slice(2)) <= 3 ? 'soon' : ''}">${d.label}</span></li>`).join('');
}

function contractPill(status) {
  if (status === 'signed') return '<span class="pill ok">서명 완료</span>';
  if (status === 'sent') return '<span class="pill info">서명 대기</span>';
  return '<span class="pill warn">미작성</span>';
}

function renderEmployees() {
  $('#employeeRows').innerHTML = state.employees.map((e) => `
    <tr>
      <td><strong>${e.name}</strong><br><span class="muted">${e.phone}</span></td>
      <td>${e.type === 'hourly' ? '시급제' : '월급제'} ${contractPill(e.contract)}</td>
      <td>${e.type === 'hourly' ? `시급 ${won(e.wage)}` : `월 ${won(e.wage)}`}${minWageViolation(e) ? ' <span class="pill warn">최저임금 미달</span>' : ''}</td>
      <td>주 ${e.days}일 · 일 ${e.hours}시간</td>
      <td>${e.insured ? '<span class="pill ok">가입</span>' : '<span class="pill">미가입</span>'}</td>
      <td>${e.joined}</td>
      <td><button class="link" data-remove="${e.id}">삭제</button></td>
    </tr>`).join('');
}

function employeeOptions(selectedId) {
  return state.employees.map((e) => `<option value="${e.id}" ${e.id === selectedId ? 'selected' : ''}>${e.name}</option>`).join('');
}

function renderContracts() {
  const sel = $('#contractEmployee');
  const current = sel.value || state.employees[0]?.id;
  sel.innerHTML = employeeOptions(current);
  const emp = state.employees.find((e) => e.id === sel.value);
  if (!emp) { $('#contractPreview').innerHTML = '<p class="muted">직원을 먼저 추가해 주세요.</p>'; return; }

  const endHour = 9 + Number(emp.hours) + (emp.hours >= 8 ? 1 : emp.hours >= 4 ? 0.5 : 0);
  const fmt = (h) => `${String(Math.floor(h)).padStart(2, '0')}:${h % 1 ? '30' : '00'}`;
  $('#contractPreview').innerHTML = `
    <h4>표준근로계약서</h4>
    <dl>
      <dt>사업주</dt><dd>${state.settings.bizName}</dd>
      <dt>근로자</dt><dd>${emp.name} (${emp.phone})</dd>
      <dt>계약 기간</dt><dd>${emp.joined}부터 (기간의 정함이 없음)</dd>
      <dt>근무 장소</dt><dd>${$('#contractPlace').value}</dd>
      <dt>업무 내용</dt><dd>${$('#contractDuty').value}</dd>
      <dt>소정근로시간</dt><dd>09:00 ~ ${fmt(endHour)} (휴게 ${emp.hours >= 8 ? '60' : emp.hours >= 4 ? '30' : '0'}분)</dd>
      <dt>근무일 / 휴일</dt><dd>주 ${emp.days}일 근무, 주휴일 매주 일요일</dd>
      <dt>임금</dt><dd>${emp.type === 'hourly' ? `시급 ${won(emp.wage)} (주 15시간 이상 시 주휴수당 별도)` : `월 ${won(emp.wage)} (주휴수당 포함)`}</dd>
      <dt>지급일 / 방법</dt><dd>매월 ${$('#contractPayday').value}일, 근로자 명의 계좌 입금</dd>
      <dt>연차유급휴가</dt><dd>근로기준법에서 정하는 바에 따름</dd>
      <dt>사회보험</dt><dd>${emp.insured ? '고용·산재·국민연금·건강보험 적용' : '고용·산재보험 적용 (그 외 가입 요건 충족 시 적용)'}</dd>
      <dt>계약서 교부</dt><dd>계약 체결과 동시에 근로자에게 교부함</dd>
    </dl>
    <div class="sign">
      <span>사업주: ${state.settings.bizName} (서명)</span>
      <span>근로자: ${emp.name} ${emp.contract === 'signed' ? '✍️ 서명 완료' : '(서명)'}</span>
    </div>`;
  const msg = { none: '아직 서명을 요청하지 않았어요.', sent: `${emp.name}님에게 카톡으로 서명 요청을 보냈어요. 서명을 기다리는 중이에요.`, signed: '✅ 서명이 완료돼서 계약서가 보관됐어요. 근로자에게도 사본이 전달됐어요.' };
  $('#contractStatus').textContent = msg[emp.contract];
}

function renderAttendance() {
  const sel = $('#attEmployee');
  const current = sel.value || state.employees[0]?.id;
  sel.innerHTML = employeeOptions(current);
  if (!$('#attDate').value) $('#attDate').value = todayStr();
  const names = Object.fromEntries(state.employees.map((e) => [e.id, e.name]));
  const rows = [...state.attendance].sort((a, b) => b.date.localeCompare(a.date)).slice(0, 60);
  $('#attRows').innerHTML = rows.map((r) => {
    const m = r.out ? dayMinutes(r) : null;
    const h = (min) => (min / 60).toFixed(1);
    return `<tr>
      <td>${r.date}</td><td>${names[r.empId] || '-'}</td><td>${r.in}</td><td>${r.out || '<span class="pill info">근무 중</span>'}</td>
      <td>${r.breakMin}분</td><td>${m ? h(m.worked) + 'h' : '-'}</td><td>${m && m.overtime ? h(m.overtime) + 'h' : '-'}</td><td>${m && m.night ? h(m.night) + 'h' : '-'}</td>
      <td><button class="link" data-remove-att="${r.id}">삭제</button></td></tr>`;
  }).join('');
}

function renderPayroll() {
  if (!$('#payMonth').value) $('#payMonth').value = thisMonth();
  const month = $('#payMonth').value;
  const sent = state.payslipsSent[month] || {};
  $('#payRows').innerHTML = state.employees.map((e) => {
    const p = calcPayroll(e, month);
    return `<tr>
      <td><strong>${e.name}</strong><br><span class="muted">${p.days}일 · ${p.workedH.toFixed(1)}시간</span></td>
      <td>${won(p.basePay)}</td><td>${won(p.weeklyHolidayPay)}</td><td>${won(p.extraPay)}</td>
      <td><strong>${won(p.gross)}</strong></td><td>${won(p.deductions)}</td><td><strong>${won(p.net)}</strong></td>
      <td><button class="link" data-payslip="${e.id}">보기</button> ${sent[e.id] ? '<span class="pill ok">발송됨</span>' : ''}</td></tr>`;
  }).join('');
}

function renderSettings() {
  $('#setBizName').value = state.settings.bizName;
  $('#setBizSize').value = state.settings.size;
  $('#setMinWage').value = state.settings.minWage;
}

// ---------- 직원 화면 ----------
const DOW = ['월', '화', '수', '목', '금', '토', '일'];

function renderStaff() {
  const sel = $('#staffEmployee');
  const current = session?.role === 'staff' ? session.empId : (sel.value || state.employees[0]?.id);
  sel.innerHTML = employeeOptions(current);
  const emp = state.employees.find((e) => e.id === sel.value);
  if (!emp) return;

  const today = todayStr();
  $('#staffBiz').textContent = state.settings.bizName;
  $('#staffHello').textContent = `${emp.name}님, 안녕하세요`;
  $('#staffToday').textContent = `${today.slice(5).replace('-', '/')} (${DOW[(new Date(today).getDay() + 6) % 7]})`;

  const rec = state.attendance.find((r) => r.empId === emp.id && r.date === today);
  const btn = $('#btnStaffClock');
  if (!rec) {
    $('#staffStatus').textContent = '아직 출근 전이에요.';
    btn.textContent = '출근하기';
    btn.disabled = false;
  } else if (!rec.out) {
    $('#staffStatus').innerHTML = `<span class="pill info">근무 중</span> ${rec.in} 출근`;
    btn.textContent = '퇴근하기';
    btn.disabled = false;
  } else {
    $('#staffStatus').innerHTML = `<span class="pill ok">퇴근 완료</span> ${rec.in} ~ ${rec.out}`;
    btn.textContent = '오늘 근무 끝';
    btn.disabled = true;
  }

  // 이번 주 (월~일)
  const monday = new Date(weekKey(today));
  let weekMin = 0;
  $('#staffWeek').innerHTML = DOW.map((d, i) => {
    const date = new Date(monday);
    date.setDate(monday.getDate() + i);
    const ds = date.toISOString().slice(0, 10);
    const r = state.attendance.find((x) => x.empId === emp.id && x.date === ds);
    const min = r && r.out ? dayMinutes(r).worked : 0;
    weekMin += min;
    return `<li class="${ds === today ? 'today' : ''}"><span>${d}</span><strong>${r ? (r.out ? (min / 60).toFixed(1) + 'h' : '근무중') : '-'}</strong></li>`;
  }).join('');

  const weekH = weekMin / 60;
  const fill = $('#staffBarFill');
  fill.style.width = `${Math.min(weekH / 52, 1) * 100}%`;
  fill.className = weekH > 52 ? 'over' : weekH > 40 ? 'extra' : '';
  $('#staffWeekTotal').textContent = `이번 주 ${weekH.toFixed(1)}시간`;

  const contract = { none: '<span class="pill warn">작성 전</span>', sent: '<button class="link" id="btnStaffSign">서명하기</button>', signed: '<span class="pill ok">서명 완료</span>' };
  $('#staffContract').innerHTML = contract[emp.contract];

  const month = thisMonth();
  $('#staffPayslipLabel').textContent = `${month} 임금명세서`;
  $('#staffPayslip').innerHTML = (state.payslipsSent[month] || {})[emp.id]
    ? `<button class="link" data-payslip="${emp.id}">보기</button>`
    : '<span class="muted">발송 전</span>';
}

// ---------- 명세서 ----------
let payslipEmpId = null;

function openPayslip(empId) {
  const emp = state.employees.find((e) => e.id === empId);
  const month = $('#payMonth').value;
  const p = calcPayroll(emp, month);
  payslipEmpId = empId;
  const rateText = won(p.rate) + (emp.type === 'monthly' ? ' (월급 ÷ 209)' : '');
  $('#payslipBody').innerHTML = `
    <h4>임금명세서</h4>
    <dl>
      <dt>성명</dt><dd>${emp.name}</dd>
      <dt>귀속월 / 지급일</dt><dd>${month} / 다음 달 ${$('#contractPayday').value}일</dd>
      <dt>근로일수</dt><dd>${p.days}일 (총 ${p.workedH.toFixed(1)}시간, 연장 ${p.overtimeH.toFixed(1)}시간, 야간 ${p.nightH.toFixed(1)}시간)</dd>
      <dt>통상시급</dt><dd>${rateText}</dd>
    </dl>
    <table>
      <thead><tr><th>지급 항목</th><th>계산 방법</th><th class="num">금액</th></tr></thead>
      <tbody>
        <tr><td>기본급</td><td>${emp.type === 'hourly' ? `${p.workedH.toFixed(1)}시간 × ${won(p.rate)}` : '월 고정급'}</td><td class="num">${won(p.basePay)}</td></tr>
        <tr><td>주휴수당</td><td>${emp.type === 'hourly' ? '주 15시간 이상 주마다 (근로시간/40×8)시간' : '월급에 포함'}</td><td class="num">${won(p.weeklyHolidayPay)}</td></tr>
        <tr><td>연장·야간수당</td><td>${state.settings.size === 'over5' ? '가산 50% 적용' : (emp.type === 'monthly' ? `연장 ${p.overtimeH.toFixed(1)}시간 × 통상시급 (5인 미만: 가산 없음)` : '5인 미만: 가산 없음')}</td><td class="num">${won(p.extraPay)}</td></tr>
        <tr><td colspan="2"><strong>지급 합계</strong></td><td class="num"><strong>${won(p.gross)}</strong></td></tr>
      </tbody>
    </table>
    <table>
      <thead><tr><th>공제 항목</th><th class="num">금액</th></tr></thead>
      <tbody>
        <tr><td>국민연금 (4.75%)</td><td class="num">${won(p.pension)}</td></tr>
        <tr><td>건강보험 (3.595%)</td><td class="num">${won(p.health)}</td></tr>
        <tr><td>장기요양 (건보료의 13.14%)</td><td class="num">${won(p.ltc)}</td></tr>
        <tr><td>고용보험 (0.9%)</td><td class="num">${won(p.employment)}</td></tr>
        <tr><td>소득세 (간이세액 근사)</td><td class="num">${won(p.incomeTax)}</td></tr>
        <tr><td>지방소득세</td><td class="num">${won(p.localTax)}</td></tr>
        <tr><td><strong>공제 합계</strong></td><td class="num"><strong>${won(p.deductions)}</strong></td></tr>
      </tbody>
    </table>
    <p style="text-align:right;font-size:18px;margin:16px 0 0">실지급액 <strong>${won(p.net)}</strong></p>`;
  $('#payslipDialog').showModal();
}

// ---------- 이벤트 ----------
function toast(msg) {
  const el = $('#toast');
  el.textContent = msg;
  el.classList.add('show');
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => el.classList.remove('show'), 2400);
}

function go(view) {
  document.querySelectorAll('.tabs button').forEach((b) => b.classList.toggle('active', b.dataset.view === view));
  document.querySelectorAll('.view').forEach((v) => v.classList.toggle('active', v.id === `view-${view}`));
}

$('#tabs').addEventListener('click', (e) => {
  if (e.target.dataset.view) go(e.target.dataset.view);
});

document.addEventListener('click', (e) => {
  const t = e.target;
  const goto = t.closest('[data-goto]');
  if (goto) go(goto.dataset.goto);
  if (t.dataset.remove && confirm('이 직원을 삭제할까요? 출퇴근 기록도 함께 지워져요.')) {
    state.employees = state.employees.filter((x) => x.id !== t.dataset.remove);
    state.attendance = state.attendance.filter((x) => x.empId !== t.dataset.remove);
    save(); renderAll();
  }
  if (t.dataset.removeAtt) {
    state.attendance = state.attendance.filter((x) => x.id !== t.dataset.removeAtt);
    save(); renderAll();
  }
  if (t.dataset.payslip) openPayslip(t.dataset.payslip);
});

$('#btnAddEmployee').addEventListener('click', () => {
  $('#employeeForm').reset();
  $('#employeeForm').joined.value = todayStr();
  $('#employeeDialog').showModal();
});

$('#employeeDialog').addEventListener('close', () => {
  if ($('#employeeDialog').returnValue !== 'ok') return;
  const f = $('#employeeForm');
  state.employees.push({
    id: uid(), name: f.name.value.trim(), phone: f.phone.value.trim(), type: f.type.value,
    wage: Number(f.wage.value), days: Number(f.days.value), hours: Number(f.hours.value),
    joined: f.joined.value, insured: f.insured.checked, contract: 'none',
  });
  save(); renderAll();
  toast('직원을 추가했어요. 근로계약서를 작성해 주세요.');
});

['#contractEmployee', '#contractPlace', '#contractDuty', '#contractPayday'].forEach((s) => $(s).addEventListener('input', renderContracts));

$('#btnSendContract').addEventListener('click', () => {
  const emp = state.employees.find((e) => e.id === $('#contractEmployee').value);
  if (!emp) return;
  emp.contract = emp.contract === 'signed' ? 'signed' : 'sent';
  save(); renderAll();
  toast(`${emp.name}님(${emp.phone})에게 카톡 알림톡으로 서명 링크를 보냈어요. (데모)`);
});

$('#btnSignContract').addEventListener('click', () => {
  const emp = state.employees.find((e) => e.id === $('#contractEmployee').value);
  if (!emp) return;
  emp.contract = 'signed';
  save(); renderAll();
  toast(`${emp.name}님이 서명했어요. 계약서 사본이 자동으로 전달됐어요. (데모)`);
});

$('#attForm').addEventListener('submit', (e) => {
  e.preventDefault();
  state.attendance.push({ id: uid(), empId: $('#attEmployee').value, date: $('#attDate').value, in: $('#attIn').value, out: $('#attOut').value, breakMin: Number($('#attBreak').value) });
  save(); renderAll();
  toast('출퇴근 기록을 추가했어요.');
});

const nowTime = () => new Date().toTimeString().slice(0, 5);

$('#btnCheckIn').addEventListener('click', () => {
  const empId = $('#attEmployee').value;
  if (state.attendance.some((r) => r.empId === empId && r.date === todayStr() && !r.out)) return toast('이미 출근 처리돼 있어요.');
  state.attendance.push({ id: uid(), empId, date: todayStr(), in: nowTime(), out: '', breakMin: 0 });
  save(); renderAll();
  toast('출근을 기록했어요.');
});

$('#btnCheckOut').addEventListener('click', () => {
  const empId = $('#attEmployee').value;
  const rec = state.attendance.find((r) => r.empId === empId && r.date === todayStr() && !r.out);
  if (!rec) return toast('오늘 출근 기록이 없어요.');
  rec.out = nowTime();
  save(); renderAll();
  toast('퇴근을 기록했어요.');
});

$('#payMonth').addEventListener('change', renderPayroll);

$('#staffEmployee').addEventListener('change', renderStaff);

$('#btnStaffClock').addEventListener('click', () => {
  const empId = $('#staffEmployee').value;
  const rec = state.attendance.find((r) => r.empId === empId && r.date === todayStr());
  if (!rec) state.attendance.push({ id: uid(), empId, date: todayStr(), in: nowTime(), out: '', breakMin: 0 });
  else if (!rec.out) rec.out = nowTime();
  save(); renderAll();
  toast(rec ? '퇴근을 기록했어요. 오늘도 수고했어요.' : '출근을 기록했어요.');
});

document.addEventListener('click', (e) => {
  if (e.target.id !== 'btnStaffSign') return;
  const emp = state.employees.find((x) => x.id === $('#staffEmployee').value);
  emp.contract = 'signed';
  save(); renderAll();
  toast('근로계약서에 서명했어요. 사본이 보관함에 저장됐어요. (데모)');
});

$('#btnClosePayslip').addEventListener('click', () => $('#payslipDialog').close());
$('#btnSendPayslip').addEventListener('click', () => {
  const month = $('#payMonth').value;
  const emp = state.employees.find((e) => e.id === payslipEmpId);
  state.payslipsSent[month] = { ...(state.payslipsSent[month] || {}), [payslipEmpId]: true };
  save(); renderAll();
  $('#payslipDialog').close();
  toast(`${emp.name}님에게 ${month} 임금명세서를 카톡으로 보냈어요. (데모)`);
});

$('#btnSaveSettings').addEventListener('click', () => {
  state.settings.bizName = $('#setBizName').value.trim() || '내 사업장';
  state.settings.size = $('#setBizSize').value;
  state.settings.minWage = Number($('#setMinWage').value) || 10320;
  save(); renderAll();
  toast('설정을 저장했어요.');
});

$('#btnResetDemo').addEventListener('click', () => {
  if (!confirm('데모 데이터로 되돌릴까요?')) return;
  state = seed();
  state.settings.registered = true;
  save(); renderAll();
  toast('데모 데이터로 초기화했어요.');
});

// ---------- 로그인 · 가입 (화면 흐름만, 실제 인증은 백엔드에서) ----------
const SESSION_KEY = 'harujeongsan-session';
let session = loadSession();

function loadSession() {
  try {
    return JSON.parse(localStorage.getItem(SESSION_KEY));
  } catch {
    return null;
  }
}

function saveSession() {
  try {
    if (session) localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    else localStorage.removeItem(SESSION_KEY);
  } catch {
    // 저장이 막혀도 이번 화면에서는 동작
  }
}

function showScreen(name) {
  document.querySelectorAll('.screen').forEach((s) => { s.hidden = s.id !== `screen-${name}`; });
  $('#app').hidden = name !== 'app';
  window.scrollTo(0, 0);
}

function route() {
  if (session?.role === 'staff' && !state.employees.some((e) => e.id === session.empId)) {
    session = null; // 퇴사 처리 등으로 직원 정보가 없어진 경우
    saveSession();
  }
  if (!session) return showScreen('landing');
  document.body.classList.toggle('staff-mode', session.role === 'staff');
  $('#contractPayday').value = state.settings.payday || 10;
  showScreen('app');
  renderAll();
  go(session.role === 'staff' ? 'staff' : 'dashboard');
}

const digits = (s) => s.replace(/\D/g, '');

$('#btnKakao').addEventListener('click', () => {
  // 실제 서비스: 카카오 OAuth → 기존 회원이면 로그인, 처음이면 사업장 등록
  if (!state.settings.registered) return showScreen('onboard');
  session = { role: 'owner' };
  saveSession(); route();
});

$('#onboardForm').addEventListener('submit', (e) => {
  e.preventDefault();
  const f = e.target;
  Object.assign(state.settings, {
    bizName: f.bizName.value.trim(), size: f.size.value, payday: Number(f.payday.value), registered: true,
  });
  save();
  session = { role: 'owner' };
  saveSession(); route();
  toast(`${state.settings.bizName} 등록 완료! 데모 직원 3명이 들어 있어요.`);
});

$('#btnStaffEntry').addEventListener('click', () => {
  $('#staffLoginForm').reset();
  $('#codeField').hidden = true;
  $('#btnVerify').hidden = true;
  $('#demoPhones').textContent = `데모 번호: ${state.employees.map((e) => `${e.phone} (${e.name})`).join(', ')}`;
  showScreen('staffLogin');
});

let pendingStaffId = null;

$('#btnSendCode').addEventListener('click', () => {
  const phone = digits($('#staffLoginForm').phone.value);
  const emp = state.employees.find((x) => digits(x.phone) === phone);
  if (!emp) return toast('등록된 번호가 아니에요. 사장님께 확인해 주세요.');
  pendingStaffId = emp.id;
  $('#codeField').hidden = false;
  $('#btnVerify').hidden = false;
  toast('(데모) 인증번호 123456 을 보냈어요.');
});

$('#staffLoginForm').addEventListener('submit', (e) => {
  e.preventDefault();
  if (e.target.code.value !== '123456') return toast('인증번호가 맞지 않아요.');
  session = { role: 'staff', empId: pendingStaffId };
  saveSession(); route();
  toast('본인 확인이 끝났어요.');
});

$('#btnLogout').addEventListener('click', () => {
  session = null;
  saveSession();
  document.body.classList.remove('staff-mode');
  showScreen('landing');
});

document.addEventListener('click', (e) => {
  const target = e.target.closest('[data-screen]');
  if (target) showScreen(target.dataset.screen);
});

route();
