// ==========================================
//  TASKFLOW — MAIN JAVASCRIPT
// ==========================================

(function () {
  'use strict';

  // ── Sidebar Toggle ──────────────────────
  function toggleSidebar() {
    const sidebar = document.getElementById('sidebar');
    const mainContent = document.querySelector('.main-content');
    if (!sidebar) return;

    if (window.innerWidth <= 768) {
      sidebar.classList.toggle('open');
    } else {
      sidebar.classList.toggle('collapsed');
      if (mainContent) {
        mainContent.classList.toggle('sidebar-collapsed');
      }
    }
  }
  window.toggleSidebar = toggleSidebar;

  // ── Flash auto-dismiss ───────────────────
  function initFlash() {
    const flashes = document.querySelectorAll('.flash');
    flashes.forEach(flash => {
      setTimeout(() => {
        flash.style.transition = 'opacity 0.4s ease, transform 0.4s ease';
        flash.style.opacity = '0';
        flash.style.transform = 'translateY(-8px)';
        setTimeout(() => flash.remove(), 400);
      }, 5000);
    });
  }

  // ── Active nav highlight ─────────────────
  function initNavHighlight() {
    const path = window.location.pathname;
    const navItems = document.querySelectorAll('.nav-item');
    navItems.forEach(item => {
      const href = item.getAttribute('href');
      if (href && path.startsWith(href) && href !== '/') {
        item.classList.add('active');
      }
    });
  }

  // ── Close sidebar on outside click (mobile) ─
  function initMobileClose() {
    document.addEventListener('click', (e) => {
      if (window.innerWidth > 768) return;
      const sidebar = document.getElementById('sidebar');
      const toggleBtn = document.getElementById('sidebarToggle');
      const mobileBtn = document.querySelector('.mobile-menu-btn');
      if (!sidebar) return;

      const clickedOutside = !sidebar.contains(e.target)
        && (!toggleBtn || !toggleBtn.contains(e.target))
        && (!mobileBtn || !mobileBtn.contains(e.target));

      if (clickedOutside && sidebar.classList.contains('open')) {
        sidebar.classList.remove('open');
      }
    });
  }

  // ── Confirm deletes ───────────────────────
  function initConfirmForms() {
    document.querySelectorAll('[data-confirm]').forEach(el => {
      el.addEventListener('click', (e) => {
        const msg = el.getAttribute('data-confirm') || 'Are you sure?';
        if (!confirm(msg)) e.preventDefault();
      });
    });
  }

  // ── Date formatting ───────────────────────
  function highlightDueDates() {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    document.querySelectorAll('.due-date').forEach(el => {
      const text = el.textContent.trim();
      if (!text || text === '—') return;
      const d = new Date(text);
      if (isNaN(d.getTime())) return;
      if (d < today) {
        el.classList.add('overdue');
      }
    });
  }

  // ── Animate stat numbers ─────────────────
  function animateCounters() {
    document.querySelectorAll('.stat-card-value').forEach(el => {
      const target = parseInt(el.textContent, 10);
      if (isNaN(target) || target === 0) return;
      let count = 0;
      const step = Math.ceil(target / 20);
      const timer = setInterval(() => {
        count = Math.min(count + step, target);
        el.textContent = count;
        if (count >= target) clearInterval(timer);
      }, 30);
    });
  }

  // ── Progress bar animation ───────────────
  function animateProgressBars() {
    document.querySelectorAll('.progress-fill').forEach(el => {
      const width = el.style.width;
      el.style.width = '0%';
      requestAnimationFrame(() => {
        setTimeout(() => {
          el.style.width = width;
        }, 100);
      });
    });
  }

  // ── Table row hover effect ───────────────
  function initTableEffects() {
    document.querySelectorAll('.data-table tbody tr').forEach(row => {
      row.style.transition = 'background 0.15s ease';
    });
  }

  // ── Keyboard shortcut: '/' focuses search ─
  function initKeyboardShortcuts() {
    document.addEventListener('keydown', (e) => {
      if (e.key === '/' && document.activeElement.tagName !== 'INPUT' && document.activeElement.tagName !== 'TEXTAREA') {
        e.preventDefault();
        const search = document.getElementById('globalSearch');
        if (search) search.focus();
      }
      if (e.key === 'Escape') {
        const search = document.getElementById('globalSearch');
        if (search && document.activeElement === search) search.blur();
        const sidebar = document.getElementById('sidebar');
        if (sidebar && sidebar.classList.contains('open')) sidebar.classList.remove('open');
      }
    });
  }

  // ── Sticky table header shadow ───────────
  function initScrollEffects() {
    const topbar = document.querySelector('.topbar');
    if (!topbar) return;
    const mainContent = document.querySelector('.main-content');
    if (mainContent) {
      mainContent.addEventListener('scroll', () => {
        topbar.style.boxShadow = mainContent.scrollTop > 10
          ? '0 2px 12px rgba(0,0,0,0.4)'
          : 'none';
      });
    }
  }

  // ── Tooltip (title attr) ─────────────────
  function initTooltips() {
    // Browser default title tooltips work fine for buttons
  }

  // ── Select auto-submit ───────────────────
  function initAutoSubmit() {
    document.querySelectorAll('select[data-autosubmit]').forEach(sel => {
      sel.addEventListener('change', () => sel.closest('form')?.submit());
    });
  }

  // ── Init ─────────────────────────────────
  document.addEventListener('DOMContentLoaded', () => {
    initFlash();
    initNavHighlight();
    initMobileClose();
    initConfirmForms();
    highlightDueDates();
    animateCounters();
    animateProgressBars();
    initTableEffects();
    initKeyboardShortcuts();
    initScrollEffects();
    initAutoSubmit();
  });
})();
