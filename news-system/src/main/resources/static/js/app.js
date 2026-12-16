(function () {
    'use strict';

    function setupAdminSidebar() {
        var toggle = document.getElementById('adminMenuToggle');
        var sidebar = document.getElementById('adminSidebar');
        if (!toggle || !sidebar) {
            return;
        }
        toggle.addEventListener('click', function (event) {
            event.stopPropagation();
            document.body.classList.toggle('sidebar-open');
        });
        document.addEventListener('click', function (event) {
            if (!document.body.classList.contains('sidebar-open')) {
                return;
            }
            if (!sidebar.contains(event.target) && event.target !== toggle) {
                document.body.classList.remove('sidebar-open');
            }
        });
        window.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') {
                document.body.classList.remove('sidebar-open');
            }
        });
    }

    function fadeAlerts() {
        var alerts = document.querySelectorAll('.flash-stack .alert');
        if (!alerts.length) {
            return;
        }
        window.setTimeout(function () {
            alerts.forEach(function (alert) {
                alert.classList.add('alert-fading');
            });
        }, 6000);
    }

    document.addEventListener('DOMContentLoaded', function () {
        setupAdminSidebar();
        fadeAlerts();
    });
})();
