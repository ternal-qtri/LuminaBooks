// assets/js/main.js
document.addEventListener('DOMContentLoaded', () => {
  // Initialize Lenis for Smooth Scrolling
  const lenis = new Lenis({
    duration: 1.2,
    easing: (t) => Math.min(1, 1.001 - Math.pow(2, -10 * t)),
    smooth: true,
    mouseMultiplier: 1,
  });

  function raf(time) {
    lenis.raf(time);
    requestAnimationFrame(raf);
  }
  requestAnimationFrame(raf);

  // Sync Lenis with GSAP ScrollTrigger
  if (typeof ScrollTrigger !== 'undefined') {
    lenis.on('scroll', ScrollTrigger.update);
    gsap.ticker.add((time) => {
      lenis.raf(time * 1000);
    });
    gsap.ticker.lagSmoothing(0);
  }

  // Sticky Header Effect
  const header = document.querySelector('.site-header');
  if (header) {
    window.addEventListener('scroll', () => {
      if (window.scrollY > 50) {
        header.classList.add('scrolled');
      } else {
        header.classList.remove('scrolled');
      }
    });
  }

  // Initialize Tooltips & Popovers (Bootstrap)
  const tooltipTriggerList = document.querySelectorAll('[data-bs-toggle="tooltip"]');
  if (typeof bootstrap !== 'undefined' && tooltipTriggerList.length > 0) {
    [...tooltipTriggerList].map(tooltipTriggerEl => new bootstrap.Tooltip(tooltipTriggerEl));
  }

  // Chat Widget Logic
  const chatWidget = document.getElementById('chatWidget');
  const chatToggleBtn = document.getElementById('chatToggleBtn');
  const chatCloseBtn = document.getElementById('chatCloseBtn');

  if (chatWidget && chatToggleBtn && chatCloseBtn) {
    chatToggleBtn.addEventListener('click', () => {
      chatWidget.classList.toggle('open');
      const icon = chatToggleBtn.querySelector('i');
      if (chatWidget.classList.contains('open')) {
        icon.classList.remove('fa-comment-dots');
        icon.classList.add('fa-xmark');
      } else {
        icon.classList.remove('fa-xmark');
        icon.classList.add('fa-comment-dots');
      }
    });

    chatCloseBtn.addEventListener('click', () => {
      chatWidget.classList.remove('open');
      const icon = chatToggleBtn.querySelector('i');
      icon.classList.remove('fa-xmark');
      icon.classList.add('fa-comment-dots');
    });
  }
});
