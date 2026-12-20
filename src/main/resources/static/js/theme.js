/* Applied synchronously in <head> to avoid a flash of the wrong theme. */
(function () {
    try {
        var saved = localStorage.getItem('ss-theme');
        var theme = saved || (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
        document.documentElement.setAttribute('data-bs-theme', theme);
        if (localStorage.getItem('ss-sidebar') === 'collapsed') {
            document.documentElement.classList.add('ss-pre-collapsed');
        }
    } catch (e) { /* storage unavailable */ }
})();
