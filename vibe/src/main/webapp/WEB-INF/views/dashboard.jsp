<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>Vibe — Dashboard</title>
  <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,700;0,900;1,400&family=DM+Sans:wght@300;400;500&display=swap" rel="stylesheet"/>
  <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css"/>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css"/>
</head>
<body class="dashboard-body">

<!-- SIDEBAR -->
<aside class="sidebar">
  <div class="sidebar-top">
    <div class="logo">vibe<span>.</span></div>
    <div class="user-badge">
      <c:if test="${not empty user.pictureUrl}">
        <img src="${user.pictureUrl}" alt="profile" class="user-avatar"/>
      </c:if>
      <div>
        <div class="user-name"><c:out value="${user.firstName}"/></div>
        <div class="user-type">${user.personalityType.emoji} ${user.personalityType.displayName}</div>
      </div>
    </div>
  </div>

  <nav class="sidebar-nav">
    <button class="nav-item active" onclick="showTab('places')" id="tabPlaces">
      <span>📍</span> Places
    </button>
    <button class="nav-item" onclick="showTab('activities')" id="tabActivities">
      <span>🎯</span> Activities
    </button>
    <button class="nav-item" onclick="showModal('feedbackModal')" id="tabFeedback">
      <span>💬</span> Give Feedback
    </button>
  </nav>

  <div class="sidebar-footer">
    <a href="${pageContext.request.contextPath}/quiz" class="retake-link">Retake Quiz</a>
    <a href="${pageContext.request.contextPath}/auth/logout" class="logout-link">Sign Out</a>
  </div>
</aside>

<!-- MAIN CONTENT -->
<main class="main-content">

  <!-- Welcome Banner -->
  <c:if test="${welcome}">
  <div class="welcome-banner">
    <div>
      <strong>${user.personalityType.emoji} You're ${user.personalityType.displayName}!</strong>
      ${user.personalityType.description}
    </div>
    <button onclick="this.parentElement.remove()">✕</button>
  </div>
  </c:if>

  <!-- Top bar -->
  <div class="topbar">
    <div class="search-wrap">
      <input type="text" id="searchInput" class="search-input" placeholder="Search places or activities..."/>
      <button onclick="doSearch()" class="search-btn">Search</button>
    </div>
    <button class="location-btn" onclick="getLocation()">
      📍 Use My Location
    </button>
  </div>

  <!-- Map -->
  <div id="map"></div>

  <!-- PLACES TAB -->
  <div id="placesTab" class="results-section">
    <div class="section-header">
      <h2>Places for <em>${user.personalityType.displayName}</em></h2>
      <span class="personality-pill">${user.personalityType.emoji} ${user.personalityType.displayName}</span>
    </div>
    <div id="placesLoading" class="loading-state">
      <div class="spinner"></div>
      <p>Finding places near you...</p>
    </div>
    <div id="placesGrid" class="cards-grid" style="display:none"></div>
    <div id="placesEmpty" class="empty-state" style="display:none">
      <p>📍 Share your location to see places near you.</p>
      <button onclick="getLocation()" class="btn-primary">Enable Location</button>
    </div>
  </div>

  <!-- ACTIVITIES TAB -->
  <div id="activitiesTab" class="results-section" style="display:none">
    <div class="section-header">
      <h2>Activities for <em>${user.personalityType.displayName}</em></h2>
      <span class="personality-pill">${user.personalityType.emoji} ${user.personalityType.displayName}</span>
    </div>
    <div id="activitiesLoading" class="loading-state">
      <div class="spinner"></div>
      <p>Finding activities near you...</p>
    </div>
    <div id="activitiesGrid" class="cards-grid" style="display:none"></div>
    <div id="activitiesEmpty" class="empty-state" style="display:none">
      <p>🎯 Share your location to find activities.</p>
      <button onclick="getLocation()" class="btn-primary">Enable Location</button>
    </div>
  </div>

</main>

<!-- REVIEW MODAL -->
<div id="reviewModal" class="modal-overlay" style="display:none">
  <div class="modal">
    <div class="modal-header">
      <h3 id="reviewModalTitle">Leave a Review</h3>
      <button onclick="closeModal('reviewModal')">✕</button>
    </div>
    <div class="star-picker" id="starPicker">
      <button onclick="setRating(1)">★</button>
      <button onclick="setRating(2)">★</button>
      <button onclick="setRating(3)">★</button>
      <button onclick="setRating(4)">★</button>
      <button onclick="setRating(5)">★</button>
    </div>
    <textarea id="reviewText" placeholder="Share your experience as ${user.personalityType.displayName}..." rows="4" class="review-textarea"></textarea>
    <input type="hidden" id="reviewTargetId"/>
    <input type="hidden" id="reviewTargetType"/>
    <button onclick="submitReview()" class="btn-primary" style="width:100%">Submit Review</button>
  </div>
</div>

<!-- FEEDBACK MODAL -->
<div id="feedbackModal" class="modal-overlay" style="display:none">
  <div class="modal">
    <div class="modal-header">
      <h3>Rate the App</h3>
      <button onclick="closeModal('feedbackModal')">✕</button>
    </div>
    <div class="star-picker" id="feedbackStarPicker">
      <button onclick="setFeedbackRating(1)">★</button>
      <button onclick="setFeedbackRating(2)">★</button>
      <button onclick="setFeedbackRating(3)">★</button>
      <button onclick="setFeedbackRating(4)">★</button>
      <button onclick="setFeedbackRating(5)">★</button>
    </div>
    <select id="feedbackCategory" class="review-textarea" style="height:auto;padding:.7rem">
      <option value="GENERAL">General</option>
      <option value="RECOMMENDATIONS">Recommendations</option>
      <option value="UI">App Design</option>
      <option value="QUIZ">Personality Quiz</option>
      <option value="BUG">Bug Report</option>
      <option value="FEATURE">Feature Request</option>
    </select>
    <textarea id="feedbackComment" placeholder="Tell us what you think..." rows="3" class="review-textarea"></textarea>
    <button onclick="submitFeedback()" class="btn-primary" style="width:100%">Send Feedback</button>
    <div id="feedbackSuccess" style="display:none;text-align:center;color:var(--sage);margin-top:.8rem;">
      ✓ Thank you for your feedback!
    </div>
  </div>
</div>

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script>
  const CTX = '${pageContext.request.contextPath}';
  let map, userMarker;
  let currentLat, currentLng;
  let reviewRating = 0, feedbackRating = 0;
  let placesLoaded = false, activitiesLoaded = false;

  // ── MAP INIT ──────────────────────────────────────────────
  map = L.map('map').setView([36.1539, -95.9928], 12); // Default: Tulsa
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '© OpenStreetMap contributors'
  }).addTo(map);

  // ── LOCATION ─────────────────────────────────────────────
  function getLocation() {
    if (!navigator.geolocation) {
      alert('Geolocation is not supported by your browser.');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      pos => {
        currentLat = pos.coords.latitude;
        currentLng = pos.coords.longitude;
        map.setView([currentLat, currentLng], 14);
        if (userMarker) map.removeLayer(userMarker);
        userMarker = L.circleMarker([currentLat, currentLng], {
          radius: 8, fillColor: '#c8572b', color: '#fff', weight: 3, fillOpacity: 1
        }).addTo(map).bindPopup('You are here').openPopup();
        loadPlaces();
        loadActivities();
      },
      err => alert('Location access denied. Please enable location in your browser settings.')
    );
  }

  // ── LOAD PLACES ───────────────────────────────────────────
  async function loadPlaces() {
    if (!currentLat) return;
    document.getElementById('placesLoading').style.display = 'flex';
    document.getElementById('placesGrid').style.display = 'none';
    document.getElementById('placesEmpty').style.display = 'none';

    try {
      const res = await fetch(CTX + '/api/places?lat=' + currentLat + '&lng=' + currentLng);
      const places = await res.json();

      document.getElementById('placesLoading').style.display = 'none';

      if (!places.length) {
        document.getElementById('placesEmpty').style.display = 'block';
        return;
      }

      const grid = document.getElementById('placesGrid');
      grid.innerHTML = '';
      places.forEach(p => {
        grid.innerHTML += buildPlaceCard(p);
        if (p.latitude && p.longitude) {
          L.marker([p.latitude, p.longitude])
           .addTo(map)
           .bindPopup('<strong>' + p.name + '</strong><br/>' + (p.address || ''));
        }
      });
      grid.style.display = 'grid';
      placesLoaded = true;

    } catch (e) {
      document.getElementById('placesLoading').style.display = 'none';
      document.getElementById('placesEmpty').style.display = 'block';
    }
  }

  function buildPlaceCard(p) {
    const rating = p.googleRating ? '★ ' + p.googleRating : '';
    const dist = p.distanceKm ? (p.distanceKm < 1 ? Math.round(p.distanceKm * 1000) + 'm' : p.distanceKm.toFixed(1) + 'km') : '';
    const photo = p.photoUrl
      ? '<img src="' + p.photoUrl + '" class="card-img" alt="' + p.name + '"/>'
      : '<div class="card-img-placeholder">📍</div>';

    return '<div class="place-card">' +
      photo +
      '<div class="card-body">' +
        '<div class="card-type">' + (p.placeType || 'Place') + '</div>' +
        '<h3 class="card-title">' + p.name + '</h3>' +
        '<div class="card-meta">' +
          '<span>' + rating + '</span>' +
          '<span>' + dist + '</span>' +
          (p.priceLevelDisplay ? '<span>' + p.priceLevelDisplay + '</span>' : '') +
        '</div>' +
        (p.address ? '<div class="card-address">' + p.address + '</div>' : '') +
        '<div class="card-actions">' +
          '<button class="btn-review" onclick="openReview(' + p.id + ',\'place\',\'' + p.name + '\')">Write Review</button>' +
          (p.website ? '<a href="' + p.website + '" target="_blank" class="btn-link">Website →</a>' : '') +
        '</div>' +
        (p.vibeReviewCount > 0 ? '<div class="card-vibe-rating">Vibe: ★ ' + (p.avgVibeRating||0).toFixed(1) + ' (' + p.vibeReviewCount + ' reviews)</div>' : '') +
      '</div>' +
    '</div>';
  }

  // ── LOAD ACTIVITIES ───────────────────────────────────────
  async function loadActivities() {
    if (!currentLat) return;
    // For activities we re-use the places API with activity-type keywords
    // In production you'd have a dedicated /api/activities endpoint
    document.getElementById('activitiesLoading').style.display = 'flex';
    document.getElementById('activitiesGrid').style.display = 'none';

    try {
      const res = await fetch(CTX + '/api/places?lat=' + currentLat + '&lng=' + currentLng + '&mode=activities');
      const items = await res.json();
      document.getElementById('activitiesLoading').style.display = 'none';
      if (!items.length) {
        document.getElementById('activitiesEmpty').style.display = 'block';
        return;
      }
      const grid = document.getElementById('activitiesGrid');
      grid.innerHTML = '';
      items.forEach(p => { grid.innerHTML += buildPlaceCard(p); });
      grid.style.display = 'grid';
    } catch(e) {
      document.getElementById('activitiesLoading').style.display = 'none';
      document.getElementById('activitiesEmpty').style.display = 'block';
    }
  }

  // ── TAB SWITCHING ─────────────────────────────────────────
  function showTab(tab) {
    document.getElementById('placesTab').style.display = tab === 'places' ? 'block' : 'none';
    document.getElementById('activitiesTab').style.display = tab === 'activities' ? 'block' : 'none';
    document.querySelectorAll('.nav-item').forEach(el => el.classList.remove('active'));
    document.getElementById('tab' + tab.charAt(0).toUpperCase() + tab.slice(1)).classList.add('active');

    if (tab === 'activities' && !activitiesLoaded && currentLat) loadActivities();
  }

  // ── SEARCH ────────────────────────────────────────────────
  async function doSearch() {
    const q = document.getElementById('searchInput').value.trim();
    if (!q) return;
    if (!currentLat) { getLocation(); return; }
    try {
      const res = await fetch(CTX + '/api/places?lat=' + currentLat + '&lng=' + currentLng + '&q=' + encodeURIComponent(q));
      const places = await res.json();
      const grid = document.getElementById('placesGrid');
      grid.innerHTML = '';
      places.forEach(p => { grid.innerHTML += buildPlaceCard(p); });
      grid.style.display = 'grid';
      showTab('places');
    } catch(e) {}
  }

  // ── REVIEWS ───────────────────────────────────────────────
  function openReview(id, type, name) {
    document.getElementById('reviewTargetId').value = id;
    document.getElementById('reviewTargetType').value = type;
    document.getElementById('reviewModalTitle').textContent = 'Review: ' + name;
    reviewRating = 0;
    updateStars('starPicker', 0);
    showModal('reviewModal');
  }

  function setRating(r) { reviewRating = r; updateStars('starPicker', r); }
  function setFeedbackRating(r) { feedbackRating = r; updateStars('feedbackStarPicker', r); }

  function updateStars(pickerId, rating) {
    document.querySelectorAll('#' + pickerId + ' button').forEach((btn, i) => {
      btn.style.color = i < rating ? 'var(--gold)' : 'rgba(15,14,12,.2)';
    });
  }

  async function submitReview() {
    if (!reviewRating) { alert('Please select a star rating.'); return; }
    const body = {
      type: document.getElementById('reviewTargetType').value,
      targetId: document.getElementById('reviewTargetId').value,
      rating: reviewRating,
      text: document.getElementById('reviewText').value
    };
    try {
      const res = await fetch(CTX + '/api/reviews', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
      });
      if (res.ok) { closeModal('reviewModal'); loadPlaces(); }
    } catch(e) {}
  }

  async function submitFeedback() {
    if (!feedbackRating) { alert('Please select a star rating.'); return; }
    const body = {
      rating: feedbackRating,
      category: document.getElementById('feedbackCategory').value,
      comment: document.getElementById('feedbackComment').value
    };
    await fetch(CTX + '/api/feedback', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    });
    document.getElementById('feedbackSuccess').style.display = 'block';
    setTimeout(() => closeModal('feedbackModal'), 1800);
  }

  function showModal(id) { document.getElementById(id).style.display = 'flex'; }
  function closeModal(id) { document.getElementById(id).style.display = 'none'; }

  // Auto-get location on load
  window.onload = () => {
    getLocation();
  };
</script>
</body>
</html>
