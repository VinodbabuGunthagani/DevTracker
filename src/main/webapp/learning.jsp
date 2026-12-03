<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ page import="model.SubTopic"%>
<%@ page import="model.LearningResource"%>
<%@ page import="java.util.List"%>
<%@ page import="com.google.gson.Gson"%>
<%@ page import="model.User"%>


<%
User user = (User) session.getAttribute("user");

SubTopic sub = (SubTopic) request.getAttribute("subtopic");

if (sub == null) {
	response.sendRedirect("dashboard.jsp");
	return;
}

List<LearningResource> videos = (List<LearningResource>) request.getAttribute("videos");

String keywordJson = new Gson().toJson(sub.getAiKeywords());

int roadmapId = 0;

try {
	roadmapId = Integer.parseInt(request.getParameter("roadmapId"));
} catch (Exception e) {
	roadmapId = 0;
}
%>

<!DOCTYPE html>
<html lang="en">
<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Learn | DevTracker</title>

<link rel="stylesheet" href="css/main.css">
<link rel="stylesheet" href="css/learning.css">
<link rel="stylesheet" href="css/animation.css">
<link rel="stylesheet" href="css/auth.css">
<link rel="stylesheet" href="css/loading.css">
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@latest/tabler-icons.min.css">
<style>
.more-videos-card {
	margin-top: 32px;
	padding: 28px;
	text-align: center;
	border: 1px dashed var(--border);
	border-radius: 18px;
	background: linear-gradient(135deg, #fafafa, #ffffff);
}

.more-videos-card h3 {
	margin-bottom: 8px;
}

.more-videos-card .btn {
	margin-top: 18px;
	display: inline-flex;
}

.visual-section {
	margin-top: 32px;
}

.visual-grid {
	display: grid;
	grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
	gap: 20px;
	margin-top: 20px;
}

.visual-card {
	overflow: hidden;
	border: 1px solid var(--border);
	border-radius: 14px;
	background: white;
}

.visual-card img {
	width: 100%;
	height: 180px;
	object-fit: contain;
	background: #f5f5f5;
}

.visual-card-content {
	padding: 14px;
}

.visual-card h3 {
	font-size: 15px;
	margin-bottom: 8px;
}

.visual-card a {
	color: inherit;
	text-decoration: none;
}

.visual-status {
	margin-top: 16px;
	color: var(--text-secondary, #777);
}

.image-lightbox {
	display: none;
	position: fixed;
	z-index: 9999;
	inset: 0;
	background: rgba(0, 0, 0, 0.92);
	justify-content: center;
	align-items: center;
	padding: 30px;
}

.image-lightbox img {
	max-width: 95%;
	max-height: 90vh;
	object-fit: contain;
	border-radius: 8px;
}

.lightbox-close {
	position: absolute;
	top: 20px;
	right: 30px;
	font-size: 40px;
	color: white;
	background: none;
	border: none;
	cursor: pointer;
}
</style>
</head>

<body>

	<!-- Mobile top bar -->
	<div class="mobile-topbar">
		<a class="mobile-logo" href="dashboard.jsp"> <i
			class="ti ti-route"></i> DevTracker
		</a>
	</div>

	<div class="layout">

		<!-- Sidebar -->
		<aside class="sidebar" id="sidebar">

			<div class="sidebar-logo">
				<a class="logo-mark" href="dashboard.jsp"> <i
					class="ti ti-route"></i>
					<div>
						<div>DevTracker</div>
						<div class="logo-sub">Learning OS</div>
					</div>
				</a>
			</div>

			<nav class="nav">
				<div class="nav-section-label">Menu</div>

				<a class="nav-item" href="dashboard.jsp"> <i
					class="ti ti-layout-dashboard"></i> Dashboard
				</a> <a class="nav-item" href="create-roadmap.jsp"> <i
					class="ti ti-plus"></i> Create Roadmap
				</a>
				<%
				if (roadmapId > 0) {
				%>
				<a class="nav-item" href="openAIRoadmap?id=<%=roadmapId%>"> <i
					class="ti ti-books"></i> Syllabus
				</a> <a class="nav-item" href="schedule.jsp?roadmapId=<%=roadmapId%>">
					<i class="ti ti-calendar-week"></i> Daily Tasks
				</a> <a class="nav-item active" href=""> <i class="ti ti-notes"></i>
					Notes
				</a>
				<%
				}
				%>

				<div class="nav-section-label">Manage</div>
				<a class="nav-item" href="trash.jsp"> <i class="ti ti-recycle"></i>
					Recover Deleted
				</a>
			</nav>

			<div class="sidebar-footer">
				<div class="user-row">
					<div class="avatar">
						<i class="ti ti-user" style="font-size: 15px"></i>
					</div>
					<div class="user-info">
						<div class="user-name"><%=user.getName()%></div>
						<div class="user-plan">Free plan</div>
					</div>
					<a href="logout" class="logout-btn" title="Logout"> <i
						class="ti ti-logout"></i>
					</a>
				</div>
			</div>

		</aside>

		<main class="main">

			<div class="top-bar">

				<div>
					<h1>
						📚
						<%=sub.getName()%>
					</h1>

					<button class="lesson-check-btn"
						onclick="toggleLesson(
									<%=sub.getId()%>,
									<%=!sub.isCompleted()%>,
									this
								)">
						<%
						if (sub.isCompleted()) {
						%>
						<i class="ti ti-circle-check-filled"></i> Completed
						<%
						} else {
						%>
						<i class="ti ti-circle"></i> Mark Complete
						<%
						}
						%>
					</button>
					<button class="btn btn-sm"
						onclick="downloadPDF(<%=sub.getId()%>, this)">
						<i class="ti ti-file-download"></i> Download PDF
					</button>
				</div>

				<button class="btn" id="displayBtn" type="button"
					aria-haspopup="dialog" aria-expanded="false"
					onclick="toggleDisplayPanel()">
					<!-- desktop: icon + text -->

					<!-- mobile FAB: icon only (shown via CSS) -->
					<span class="btn-icon-only" aria-hidden="true"> <i
						class="ti ti-adjustments"></i>
					</span> <span class="btn-label">Adjust Display</span>
				</button>

				<a class="btn btn-sm" href="openAIRoadmap?id=<%=roadmapId%>"> <i
					class="ti ti-arrow-left"></i> Back
				</a>

			</div>

			<!-- Reading Mode / Display Settings popover (floats above content, fixed position) -->
			<div id="readingModeOverlay" class="reading-mode-overlay"></div>

			<div id="displayPanel" class="reading-mode-popover" role="dialog"
				aria-label="Display settings">
				<div class="reading-mode-handle"></div>

				<div class="reading-mode-header">
					<h3>Reading Mode</h3>
					<button type="button" class="reading-mode-close"
						aria-label="Close display settings" onclick="closeDisplayPanel()">
						<i class="ti ti-x"></i>
					</button>
				</div>

				<div class="reading-mode-slider-wrap">
					<input type="range" min="0" max="2" step="1" value="1"
						id="sizeSlider" oninput="changeReadingSize(this.value)"
						aria-label="Reading mode">

					<div class="reading-mode-track-labels">
						<span data-mode="0" onclick="changeReadingSize(0)">Compact</span>
						<span data-mode="1" onclick="changeReadingSize(1)">Comfortable</span>
						<span data-mode="2" onclick="changeReadingSize(2)">Focus</span>
					</div>
				</div>
			</div>

			<div class="stats-card">
				<div class="learning-wrapper">
					<div class="learning-card">
						<div class="learning-body">
							<%=sub.getAiLearning()%>
						</div>
					</div>
				</div>
			</div>
			<!-- Educational Visual Resources -->
			<div class="stats-card visual-section">

				<h2>🖼️ Educational Diagrams & Images</h2>

				<p class="muted-text">Visual explanations to help you understand
					this topic.</p>

				<div id="visualStatus" class="visual-status">Loading
					educational images...</div>

				<div id="visualGrid" class="visual-grid"></div>

			</div>
			<div class="stats-card">

				<h2>🎬 Recommended Videos</h2>

				<div class="video-grid">

					<%
					if (videos != null) {
						for (LearningResource v : videos) {
					%>

					<div class="video-card">
						<iframe src="https://www.youtube.com/embed/<%=v.getVideoId()%>"
							allowfullscreen></iframe>

						<h3><%=v.getTitle()%></h3>

						<p class="muted-text"><%=v.getChannelName()%></p>

						<p><%=v.getReason()%></p>
					</div>

					<%
					}
					}
					%>
					<div class="more-videos-card">

						<h3>Want more videos?</h3>

						<p class="muted-text">Browse more tutorials from YouTube based
							on this topic.</p>

						<a class="btn" href="searchVideos?subtopicId=<%=sub.getId()%>">
							<i class="ti ti-brand-youtube"></i> Explore More Videos
						</a>

					</div>


				</div>
			</div>

		</main>
	</div>

	<!-- Bottom tab bar (mobile only) -->
	<nav class="bottom-nav">

		<a class="bn-item" href="dashboard.jsp"> <i
			class="ti ti-layout-dashboard"></i> Dashboard
		</a> <a class="bn-item active" href=""> <i class="ti ti-notes"></i>
			Notes
		</a> <a class="bn-item" href="openAIRoadmap?id=<%=roadmapId%>"> <i
			class="ti ti-books"></i> Syllabus
		</a> <a class="bn-item " href="schedule.jsp?roadmapId=<%=roadmapId%>">
			<i class="ti ti-calendar-week"></i> Daily Tasks
		</a>

	</nav>

	<script>
/* ── keywords (your existing logic, untouched) ── */
let rawKeywords = /*= keywordJson =*/[];   // JSP fills this: <%=keywordJson%>

let keywords = [];
try {
  keywords = Array.isArray(rawKeywords) ? rawKeywords : JSON.parse(rawKeywords);
} catch (e) { keywords = []; }

let box = document.getElementById("keywordBox");

if (box) {
    keywords.forEach(k => {
        let link = document.createElement("a");
        link.className = "keyword-chip";
        link.innerText = k;
        link.href = "searchVideos?subtopicId=<%=sub.getId()%>&query=" + encodeURIComponent(k);
        box.appendChild(link);
    });
}

/* ── Mark Complete AJAX (untouched) ── */
function toggleLesson(id, completed, btn) {
  let old = btn.innerHTML;
  btn.innerHTML = "Saving…";

  fetch("updateSubTopic", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: "id=" + id + "&completed=" + completed
  })
  .then(() => {
    if (completed) {
      btn.innerHTML = '<i class="ti ti-circle-check-filled"></i> Completed';
    } else {
      btn.innerHTML = '<i class="ti ti-circle"></i> Mark Complete';
    }
    btn.setAttribute("onclick", "toggleLesson(" + id + "," + !completed + ",this)");
  })
  .catch(() => { btn.innerHTML = old; });
}

/* ══════════════════════════════════════════════════
   READING MODE / DISPLAY SETTINGS
   localStorage key preserved from the original page
══════════════════════════════════════════════════ */
(function () {
  var STORAGE_KEY = "devtracker-reading-mode";        // same key as before
  var MODES       = ["compact", "comfortable", "focus"];

  var displayBtn = document.getElementById("displayBtn");
  var panel      = document.getElementById("displayPanel");
  var overlay    = document.getElementById("readingModeOverlay");
  var slider     = document.getElementById("sizeSlider");
  var labels     = panel.querySelectorAll(".reading-mode-track-labels span");

  /* ── apply a mode by index ── */
  function applyMode(index, persist) {
    index = Math.max(0, Math.min(2, parseInt(index, 10) || 0));

    MODES.forEach(function (m) {
      document.body.classList.remove("reading-" + m);
    });
    document.body.classList.add("reading-" + MODES[index]);

    slider.value = index;

    labels.forEach(function (l) {
      l.classList.toggle("active",
        parseInt(l.getAttribute("data-mode"), 10) === index);
    });

    if (persist) {
      try { localStorage.setItem(STORAGE_KEY, MODES[index]); } catch (e) {}
    }
  }

  /* ── open / close ── */
  function openPanel() {
    panel.classList.add("is-open");
    overlay.classList.add("is-open");
    displayBtn.setAttribute("aria-expanded", "true");
  }
  function closePanel() {
    panel.classList.remove("is-open");
    overlay.classList.remove("is-open");
    displayBtn.setAttribute("aria-expanded", "false");
  }

  window.toggleDisplayPanel = function () {
    panel.classList.contains("is-open") ? closePanel() : openPanel();
  };
  window.closeDisplayPanel  = closePanel;
  window.changeReadingSize  = function (value) { applyMode(value, true); };

  overlay.addEventListener("click", closePanel);
  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape") closePanel();
  });

  /* ── restore saved preference ── */
  var saved = null;
  try { saved = localStorage.getItem(STORAGE_KEY); } catch (e) {}
  var savedIndex = MODES.indexOf(saved);
  applyMode(savedIndex >= 0 ? savedIndex : 1, false);  // default: Comfortable
})();
</script>
	<script src="js/loading.js"></script>
	<div id="loadingContainer"></div>

	<script>
window.addEventListener("DOMContentLoaded", async () => {

    const res = await fetch("includes/loading.html");
    const html = await res.text();

    document.getElementById("loadingContainer").innerHTML = html;

});
async function downloadPDF(subtopicId, btn) {

    const original = btn.innerHTML;

    btn.disabled = true;
    btn.innerHTML =
        '<i class="ti ti-loader-2 ti-spin"></i> Generating PDF...';

    try {

    	const response = await fetch(
    		    "playwrightTest?subtopicId=" + subtopicId
    		);

    		if (!response.ok) {
    		    throw new Error("Failed to generate PDF");
    		}

    		// Get filename from servlet response
    		const disposition = response.headers.get("Content-Disposition");

    		let fileName = "Lesson.pdf";

    		if (disposition) {
    		    const match = disposition.match(/filename\*=UTF-8''(.+)/);
    		    if (match) {
    		        fileName = decodeURIComponent(match[1]);
    		    }
    		}

    		const blob = await response.blob();

    		const url = window.URL.createObjectURL(blob);

    		const a = document.createElement("a");
    		a.href = url;
    		a.download = fileName;

    		document.body.appendChild(a);
    		a.click();

    		a.remove();
    		window.URL.revokeObjectURL(url);

    } catch (e) {

        alert("Failed to generate PDF.");

    } finally {

        btn.disabled = false;
        btn.innerHTML = original;

    }
}
</script>
	<script>
	document.addEventListener("DOMContentLoaded", loadVisualResources);

	async function loadVisualResources() {

	    const status = document.getElementById("visualStatus");
	    const grid = document.getElementById("visualGrid");
	    const subtopicId = <%=sub.getId()%>;

	    try {
	        const response = await fetch(
	            "<%=request.getContextPath()%>/searchVisualResources",
	            {
	                method: "POST",
	                headers: {
	                    "Content-Type": "application/x-www-form-urlencoded"
	                },
	                body: new URLSearchParams({
	                    subtopicId: subtopicId
	                })
	            }
	        );

	        if (!response.ok) {
	            throw new Error("Image request failed");
	        }

	        const resources = await response.json();
	        grid.replaceChildren();

	        if (!Array.isArray(resources) || resources.length === 0) {
	            status.textContent = "No educational images available for this topic.";
	            return;
	        }

	        resources.forEach(resource => {

	            const imageUrl = resource.imageUrl || resource.thumbnailUrl;

	            if (!imageUrl || !imageUrl.startsWith("https://")) {
	                return;
	            }

	            const card = document.createElement("div");
	            card.className = "visual-card";

	            const image = document.createElement("img");
	            image.src = imageUrl;
	            image.alt = resource.title || "Educational image";
	            image.loading = "lazy";
	            image.style.cursor = "zoom-in";

	            // Open image in lightbox
	            image.addEventListener("click", () => {
	                document.getElementById("lightboxImage").src = image.src;
	                document.getElementById("imageLightbox").style.display = "flex";
	            });

	            image.onerror = () => card.remove();

	            const content = document.createElement("div");
	            content.className = "visual-card-content";

	            const title = document.createElement("h3");
	            title.textContent = resource.title || "Educational image";
	            content.appendChild(title);

	            if (resource.sourceName) {
	                const source = document.createElement("p");
	                source.className = "muted-text";
	                source.textContent = "Source: " + resource.sourceName;
	                content.appendChild(source);
	            }

	            if (resource.sourceUrl && resource.sourceUrl.startsWith("https://")) {
	                const link = document.createElement("a");
	                link.href = resource.sourceUrl;
	                link.target = "_blank";
	                link.rel = "noopener noreferrer";
	                link.textContent = "View original source";
	                content.appendChild(link);
	            }

	            card.appendChild(image);
	            card.appendChild(content);
	            grid.appendChild(card);
	        });

	        status.textContent = grid.children.length > 0
	            ? "Showing educational images."
	            : "No usable images could be displayed.";

	    } catch (error) {
	        console.error("Visual resources error:", error);
	        status.textContent = "Unable to load educational images. Please try again later.";
	    }
	}


	// Close lightbox
	function closeLightbox() {
	    document.getElementById("imageLightbox").style.display = "none";
	    document.getElementById("lightboxImage").src = "";
	}

	// Close when clicking outside the image
	document.getElementById("imageLightbox").addEventListener("click", function(e) {
	    if (e.target === this) {
	        closeLightbox();
	    }
	});

	// Close using Escape key
	document.addEventListener("keydown", function(e) {
	    if (e.key === "Escape") {
	        closeLightbox();
	    }
	});
</script>
	<!-- Image Lightbox -->
	<div id="imageLightbox" class="image-lightbox">
		<button class="lightbox-close" onclick="closeLightbox()">×</button>
		<img id="lightboxImage" src="" alt="Expanded educational image">
	</div>
</body>
</html>
