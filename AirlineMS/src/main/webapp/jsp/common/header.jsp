<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" isELIgnored="false"%>
<link rel="stylesheet"
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">

<style>
  :root { --header-h: 64px; }
  /* Reset margin so fixed header spans full width without gaps */
  html, body { margin: 0; padding: 0; }

  .topbar {
    position: fixed;
    top: 0; left: 0;
    width: 100%;
    height: var(--header-h);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 18px;
    background: #0f172a; /* slate-900 */
    color: #fff;
    box-shadow: 0 2px 6px rgba(0,0,0,.15);
    z-index: 1000;
    box-sizing: border-box;
  }
  .topbar .welcome { font-weight: 600; letter-spacing: .2px; }

  .topbar .actions { display: flex; gap: 14px; align-items: center; }
  .topbar .actions a {
    color: #fff; text-decoration: none; font-size: 1.05rem;
    display: inline-flex; align-items: center; gap: 8px;
  }
  .icon-btn {
    display: inline-flex; width: 36px; height: 36px; border-radius: 50%;
    align-items: center; justify-content: center; background: blue; /* gray-800 */
    transition: background .2s ease;
  }
  .icon-btn:hover { background: #334155; } /* slate-700 */

  /* Spacer pushes page content below fixed header on pages that include this */
  .header-spacer { height: var(--header-h); }
</style>

<div class="topbar">
  <div class="welcome">
    <%-- Robust fallback: show userName; if missing, show email; else "Guest" --%>
    <%
      Object uObj = session.getAttribute("user");
      String displayName = "Guest";
      if (uObj != null) {
        com.airlinems.model.User u = (com.airlinems.model.User) uObj;
        if (u.getUserName() != null && !u.getUserName().isBlank()) {
          displayName = u.getUserName();
        } else if (u.getEmailId() != null && !u.getEmailId().isBlank()) {
          displayName = u.getEmailId();
        }
      }
    %>
    Welcome, <%= displayName %>
  </div>

  <div class="actions">
    <a class="icon-btn" href="${pageContext.request.contextPath}/jsp/profile.jsp" title="Profile" aria-label="Profile">
      <i class="fa-solid fa-user"></i>
    </a>
    <a class="icon-btn" href="${pageContext.request.contextPath}/auth/logout" title="Logout" aria-label="Logout">
      <i class="fa-solid fa-right-from-bracket"></i>
    </a>
  </div>
</div>

<div class="header-spacer"></div>
