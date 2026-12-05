const homeCarousel = document.querySelector('[data-home-carousel]');
const carouselSlides = Array.from(homeCarousel.querySelectorAll('[data-carousel-slide]'));
const carouselControls = homeCarousel.querySelector('[data-carousel-controls]');
const carouselPosition = homeCarousel.querySelector('[data-carousel-position]');
const carouselStatus = homeCarousel.querySelector('[data-carousel-status]');
let currentSlide = 0;

function moveCarousel(direction) {
    carouselSlides[currentSlide].hidden = true;
    currentSlide = (currentSlide + direction + carouselSlides.length) % carouselSlides.length;
    const activeSlide = carouselSlides[currentSlide];
    activeSlide.hidden = false;
    carouselPosition.textContent = `${currentSlide + 1} / ${carouselSlides.length}`;
    carouselStatus.textContent = `Example ${currentSlide + 1} of ${carouselSlides.length}: ${activeSlide.querySelector('h3').textContent}`;
}

carouselControls.querySelector('[data-carousel-previous]').addEventListener('click', () => moveCarousel(-1));
carouselControls.querySelector('[data-carousel-next]').addEventListener('click', () => moveCarousel(1));
carouselControls.addEventListener('keydown', event => {
    if (event.key === 'ArrowLeft' || event.key === 'ArrowRight') {
        event.preventDefault();
        moveCarousel(event.key === 'ArrowLeft' ? -1 : 1);
    }
});

homeCarousel.setAttribute('aria-roledescription', 'carousel');
carouselControls.hidden = false;
