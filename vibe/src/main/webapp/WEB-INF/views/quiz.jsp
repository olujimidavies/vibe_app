<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Vibe — Personality Quiz</title>
  <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,700;0,900;1,400&family=DM+Sans:wght@300;400;500&display=swap" rel="stylesheet"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css"/>
  <style>
    .quiz-wrap { min-height:100vh; background:var(--cream); padding:2rem 1rem; display:flex; flex-direction:column; align-items:center; }
    .quiz-header { text-align:center; margin-bottom:2.5rem; padding-top:4rem; }
    .quiz-header h1 { font-family:'Playfair Display',serif; font-size:2.5rem; font-weight:900; letter-spacing:-1px; }
    .quiz-header p { opacity:.6; margin-top:.5rem; }
    .progress-bar { width:100%; max-width:640px; height:6px; background:var(--sand); border-radius:3px; margin-bottom:2.5rem; }
    .progress-fill { height:100%; background:var(--clay); border-radius:3px; transition:width .4s ease; }
    .question-card { background:#fff; border-radius:1.5rem; padding:2rem 2.5rem; max-width:640px; width:100%; box-shadow:0 8px 40px rgba(15,14,12,.08); margin-bottom:1.5rem; display:none; }
    .question-card.active { display:block; }
    .q-num { font-size:.75rem; text-transform:uppercase; letter-spacing:.1em; opacity:.4; margin-bottom:.5rem; }
    .q-text { font-family:'Playfair Display',serif; font-size:1.35rem; font-weight:700; line-height:1.35; margin-bottom:1.5rem; }
    .options { display:flex; flex-direction:column; gap:.75rem; }
    .option-label { display:flex; align-items:center; gap:1rem; padding:1rem 1.2rem; border:2px solid rgba(15,14,12,.1); border-radius:.9rem; cursor:pointer; transition:border-color .2s, background .2s; }
    .option-label:hover { border-color:var(--clay); background:rgba(200,87,43,.04); }
    .option-label input[type=radio] { display:none; }
    .option-label.selected { border-color:var(--clay); background:rgba(200,87,43,.08); }
    .option-dot { width:20px; height:20px; border-radius:50%; border:2px solid rgba(15,14,12,.2); flex-shrink:0; transition:all .2s; }
    .option-label.selected .option-dot { background:var(--clay); border-color:var(--clay); }
    .option-text { font-size:.9rem; line-height:1.4; }
    .quiz-nav { display:flex; justify-content:space-between; max-width:640px; width:100%; margin-top:.5rem; }
    .btn-back { background:transparent; border:2px solid rgba(15,14,12,.15); color:var(--ink); padding:.7rem 1.6rem; border-radius:2rem; font-size:.9rem; cursor:pointer; transition:border-color .2s; }
    .btn-back:hover { border-color:var(--ink); }
    .btn-next { background:var(--ink); color:#fff; border:none; padding:.7rem 1.8rem; border-radius:2rem; font-size:.9rem; cursor:pointer; transition:background .2s; }
    .btn-next:hover { background:var(--clay); }
    .btn-submit { background:var(--clay); color:#fff; border:none; padding:.85rem 2.5rem; border-radius:2rem; font-size:1rem; font-weight:600; cursor:pointer; display:none; }
    .error-msg { color:var(--clay); font-size:.85rem; text-align:center; margin-top:.5rem; display:none; }
    .quiz-counter { font-size:.8rem; opacity:.45; }
  </style>
</head>
<body>
<div class="quiz-wrap">
  <nav style="position:fixed;top:0;left:0;right:0;z-index:100;background:rgba(245,240,232,.9);backdrop-filter:blur(12px);padding:1rem 2rem;display:flex;justify-content:space-between;align-items:center;border-bottom:1px solid rgba(15,14,12,.08);">
    <div class="logo">vibe<span>.</span></div>
    <span style="font-size:.85rem;opacity:.5;">Personality Quiz · <c:out value="${user.firstName}"/></span>
  </nav>

  <div class="quiz-header">
    <h1>Let's find your <em style="color:var(--clay);">vibe.</em></h1>
    <p>Answer honestly — there are no wrong answers. This takes about 3 minutes.</p>
  </div>

  <div class="progress-bar">
    <div class="progress-fill" id="progressFill" style="width:0%"></div>
  </div>

  <form method="post" action="${pageContext.request.contextPath}/quiz" id="quizForm">

    <c:forEach var="q" items="${questions}" varStatus="status">
      <div class="question-card ${status.first ? 'active' : ''}" data-index="${status.index}">
        <div class="q-num">Question ${status.count} of ${questions.size()}</div>
        <div class="q-text"><c:out value="${q.question}"/></div>
        <div class="options">
          <c:forEach var="opt" items="${q.options}">
            <label class="option-label">
              <input type="radio" name="q_${q.id}" value="${opt.id}"
                     onchange="onOptionSelected(this)"/>
              <div class="option-dot"></div>
              <span class="option-text"><c:out value="${opt.optionText}"/></span>
            </label>
          </c:forEach>
        </div>
      </div>
    </c:forEach>

    <div class="quiz-nav">
      <button type="button" class="btn-back" id="btnBack" onclick="prevQuestion()" style="visibility:hidden">← Back</button>
      <span class="quiz-counter" id="qCounter">1 / ${questions.size()}</span>
      <button type="button" class="btn-next" id="btnNext" onclick="nextQuestion()">Next →</button>
      <button type="submit" class="btn-submit" id="btnSubmit">Discover My Personality ✨</button>
    </div>

    <c:if test="${not empty error}">
      <div class="error-msg" style="display:block"><c:out value="${error}"/></div>
    </c:if>
  </form>

  <div class="error-msg" id="errorMsg">Please select an answer before continuing.</div>
</div>

<script>
  const totalQuestions = ${questions.size()};
  let currentIndex = 0;
  const answers = {};

  function getCards() { return document.querySelectorAll('.question-card'); }

  function onOptionSelected(radio) {
    const card = radio.closest('.question-card');
    card.querySelectorAll('.option-label').forEach(l => l.classList.remove('selected'));
    radio.closest('.option-label').classList.add('selected');
    answers[currentIndex] = radio.value;
    hideError();
  }

  function nextQuestion() {
    if (!answers[currentIndex]) { showError(); return; }
    hideError();
    const cards = getCards();
    cards[currentIndex].classList.remove('active');
    currentIndex++;
    if (currentIndex >= totalQuestions) { currentIndex = totalQuestions - 1; return; }
    cards[currentIndex].classList.add('active');
    updateNav();
  }

  function prevQuestion() {
    if (currentIndex === 0) return;
    const cards = getCards();
    cards[currentIndex].classList.remove('active');
    currentIndex--;
    cards[currentIndex].classList.add('active');
    updateNav();
  }

  function updateNav() {
    const isLast = currentIndex === totalQuestions - 1;
    document.getElementById('btnNext').style.display = isLast ? 'none' : 'block';
    document.getElementById('btnSubmit').style.display = isLast ? 'block' : 'none';
    document.getElementById('btnBack').style.visibility = currentIndex === 0 ? 'hidden' : 'visible';
    document.getElementById('qCounter').textContent = (currentIndex + 1) + ' / ' + totalQuestions;
    document.getElementById('progressFill').style.width = ((currentIndex + 1) / totalQuestions * 100) + '%';
  }

  function showError() { document.getElementById('errorMsg').style.display = 'block'; }
  function hideError() { document.getElementById('errorMsg').style.display = 'none'; }

  updateNav();
</script>
</body>
</html>
