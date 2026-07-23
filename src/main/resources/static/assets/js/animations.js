// assets/js/animations.js
document.addEventListener('DOMContentLoaded', () => {
  // Initialize AOS
  if (typeof AOS !== 'undefined') {
    AOS.init({
      duration: 800,
      once: true,
      offset: 100,
      easing: 'ease-out-cubic'
    });
  }

  // Hero Story Book Animation (GSAP)
  if (typeof gsap !== 'undefined' && typeof ScrollTrigger !== 'undefined') {
    gsap.registerPlugin(ScrollTrigger);

    const bookCover = document.querySelector('.book-cover-front');
    const heroContainer = document.querySelector('.hero-story-book');
    const bookContentRight = document.querySelector('.book-page'); // The right side revealing

    if (bookCover && heroContainer) {
      // Create a timeline for the book opening effect tied to scroll
      const tl = gsap.timeline({
        scrollTrigger: {
          trigger: heroContainer,
          start: "top top",
          end: "+=100%", // Pin for the height of the screen
          scrub: 1,
          pin: true,
          anticipatePin: 1
        }
      });

      // Perspective is set in CSS, we rotate the cover open (leftwards)
      tl.to(bookCover, {
        rotationY: -160, // Open like a book cover
        ease: "power1.inOut",
        duration: 2
      }, 0);
      
      // Fade in the content on the right page
      if(bookContentRight) {
        gsap.set(bookContentRight, { opacity: 0 });
        tl.to(bookContentRight, {
          opacity: 1,
          duration: 1
        }, 1);
      }
    }

    // Scroll Animations for Book Collections
    const books = document.querySelectorAll('.book-cover-wrapper:not(.no-animate)');
    if (books.length > 0) {
      books.forEach((book, index) => {
        gsap.from(book, {
          scrollTrigger: {
            trigger: book,
            start: "top 85%",
          },
          y: 50,
          opacity: 0,
          duration: 0.8,
          delay: (index % 4) * 0.1, // Stagger effect based on grid column
          ease: "power2.out"
        });
      });
    }
  }

  // VanillaTilt for Book Covers
  if (typeof VanillaTilt !== 'undefined') {
    const bookCovers = document.querySelectorAll('.book-cover-wrapper');
    VanillaTilt.init(bookCovers, {
      max: 5,        // Very slight tilt
      speed: 400,    // 300-400ms transition
      glare: false,  // We use custom CSS sweep light instead of default glare
      scale: 1.02    // Lift slightly
    });
  }

  // CountUp Initialization for statistics
  const statNumbers = document.querySelectorAll('.stat-number');
  if (typeof countUp !== 'undefined' && statNumbers.length > 0) {
    statNumbers.forEach(stat => {
      const target = parseInt(stat.getAttribute('data-count'), 10);
      const counter = new countUp.CountUp(stat, target, {
        duration: 2.5,
        separator: ','
      });
      
      // Trigger countup on scroll
      ScrollTrigger.create({
        trigger: stat,
        start: "top 80%",
        onEnter: () => {
          if (!counter.error) {
            counter.start();
          }
        },
        once: true
      });
    });
  }
});
