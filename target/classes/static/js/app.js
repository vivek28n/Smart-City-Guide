/**
 * SmartCity Guide - Main Client Script
 */
document.addEventListener('DOMContentLoaded', function () {
    // Mobile navigation toggle
    const navToggle = document.getElementById('navToggle');
    const navMenu = document.getElementById('navMenu');
    if (navToggle && navMenu) {
        navToggle.addEventListener('click', function () {
            navMenu.classList.toggle('d-none');
            navMenu.classList.toggle('d-flex');
        });
    }

    // Auto-dismiss alerts after 5 seconds
    const alerts = document.querySelectorAll('.alert-scg');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            alert.style.transition = 'opacity 0.5s ease';
            alert.style.opacity = '0';
            setTimeout(function () {
                alert.remove();
            }, 500);
        }, 5000);
    });

    // Rating star selector interaction for review forms
    const starContainers = document.querySelectorAll('.star-rating-select');
    starContainers.forEach(container => {
        const stars = container.querySelectorAll('.bi-star, .bi-star-fill');
        const input = container.querySelector('input[type="hidden"]');
        stars.forEach((star, index) => {
            star.addEventListener('click', () => {
                const rating = index + 1;
                if (input) input.value = rating;
                stars.forEach((s, i) => {
                    if (i < rating) {
                        s.classList.remove('bi-star');
                        s.classList.add('bi-star-fill');
                        s.style.color = '#f59e0b';
                    } else {
                        s.classList.remove('bi-star-fill');
                        s.classList.add('bi-star');
                        s.style.color = '#cbd5e1';
                    }
                });
            });
        });
    });
});
