/* SmartSchool ERP - client behaviour. No inline scripts are used (strict Content-Security-Policy). */
(function () {
    'use strict';

    const body = document.body;

    // ---------- Sidebar ----------
    if (document.documentElement.classList.contains('ss-pre-collapsed')) {
        body.classList.add('ss-collapsed');
    }
    document.querySelectorAll('[data-ss-toggle="sidebar"]').forEach(btn => btn.addEventListener('click', () => {
        if (window.innerWidth < 992) {
            body.classList.toggle('ss-mobile-open');
        } else {
            body.classList.toggle('ss-collapsed');
            localStorage.setItem('ss-sidebar', body.classList.contains('ss-collapsed') ? 'collapsed' : 'expanded');
        }
    }));
    document.querySelectorAll('.ss-backdrop').forEach(b => b.addEventListener('click', () => body.classList.remove('ss-mobile-open')));

    // ---------- Dark mode ----------
    const themeBtn = document.querySelector('[data-ss-toggle="theme"]');
    function syncThemeIcon() {
        if (!themeBtn) return;
        const dark = document.documentElement.getAttribute('data-bs-theme') === 'dark';
        themeBtn.innerHTML = dark ? '<i class="bi bi-sun"></i>' : '<i class="bi bi-moon-stars"></i>';
    }
    if (themeBtn) {
        syncThemeIcon();
        themeBtn.addEventListener('click', () => {
            const next = document.documentElement.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-bs-theme', next);
            localStorage.setItem('ss-theme', next);
            syncThemeIcon();
            document.dispatchEvent(new CustomEvent('ss:theme'));
        });
    }

    // ---------- Toast notifications from flash messages ----------
    document.querySelectorAll('.toast').forEach(el => bootstrap.Toast.getOrCreateInstance(el, { delay: 6000 }).show());

    // ---------- Confirmation dialog for destructive actions ----------
    const modalEl = document.getElementById('ssConfirmModal');
    if (modalEl) {
        const modal = new bootstrap.Modal(modalEl);
        let pendingForm = null;
        document.addEventListener('submit', e => {
            const form = e.target;
            if (form.dataset.confirm && !form.dataset.confirmed) {
                e.preventDefault();
                pendingForm = form;
                modalEl.querySelector('.ss-confirm-text').textContent = form.dataset.confirm;
                modal.show();
            }
        }, true);
        modalEl.querySelector('.ss-confirm-ok').addEventListener('click', () => {
            if (pendingForm) {
                pendingForm.dataset.confirmed = 'true';
                modal.hide();
                if (pendingForm.requestSubmit) { pendingForm.requestSubmit(); } else { pendingForm.submit(); }
            }
        });
    }

    // ---------- Prevent double submission ----------
    document.addEventListener('submit', e => {
        const form = e.target;
        if (e.defaultPrevented || form.dataset.allowResubmit) return;
        if (form.dataset.submitting) { e.preventDefault(); return; }
        form.dataset.submitting = 'true';
        form.querySelectorAll('button[type="submit"]').forEach(b => {
            b.disabled = true;
            if (b.dataset.loadingText) b.textContent = b.dataset.loadingText;
        });
        // Re-enable if the browser restores the page from cache (back button) or a download response keeps us here.
        setTimeout(() => { delete form.dataset.submitting; form.querySelectorAll('button[type="submit"]').forEach(b => b.disabled = false); }, 8000);
    });

    // ---------- Auto-submit filters ----------
    document.querySelectorAll('[data-autosubmit]').forEach(el => el.addEventListener('change', () => el.form.submit()));

    // ---------- Dependent selects: class -> section / subject ----------
    document.querySelectorAll('select[data-filter-source]').forEach(target => {
        const source = document.getElementById(target.dataset.filterSource);
        if (!source) return;
        const all = Array.from(target.querySelectorAll('option[data-parent]'));
        function apply() {
            const v = source.value;
            all.forEach(o => {
                const show = !v || o.dataset.parent === v;
                o.hidden = !show;
                o.disabled = !show;
            });
            const sel = target.selectedOptions[0];
            if (sel && sel.disabled) target.value = '';
        }
        source.addEventListener('change', apply);
        apply();
    });

    // ---------- Radio groups mirror their value into a hidden field (used by data-show-when) ----------
    document.querySelectorAll('input[type="radio"][data-sync]').forEach(radio => radio.addEventListener('change', () => {
        const target = document.getElementById(radio.dataset.sync);
        if (target && radio.checked) {
            target.value = radio.value;
            target.dispatchEvent(new Event('change'));
        }
    }));

    // ---------- Show/hide fields based on another field's value ----------
    document.querySelectorAll('[data-show-when]').forEach(el => {
        const [id, values] = el.dataset.showWhen.split('=');
        const ctl = document.getElementById(id);
        if (!ctl) return;
        const allowed = values.split('|');
        const apply = () => { el.hidden = !allowed.includes(ctl.value); };
        ctl.addEventListener('change', apply);
        apply();
    });

    // ---------- Fill amount from selected fee option ----------
    document.querySelectorAll('select[data-amount-target]').forEach(sel => {
        const target = document.getElementById(sel.dataset.amountTarget);
        sel.addEventListener('change', () => {
            const opt = sel.selectedOptions[0];
            if (opt && opt.dataset.balance && target) target.value = opt.dataset.balance;
        });
    });

    // ---------- Attendance: mark all ----------
    document.querySelectorAll('[data-mark-all]').forEach(btn => btn.addEventListener('click', () => {
        const value = btn.dataset.markAll;
        document.querySelectorAll('input[type="radio"][value="' + value + '"]').forEach(r => { r.checked = true; });
    }));

    // ---------- Rotating background images ----------
    // <div class="ss-bg" data-bg-images='["/a.jpg","/b.webp"]' data-bg-interval="8"> with a first .ss-bg-layer
    document.querySelectorAll('.ss-bg[data-bg-images]').forEach(box => {
        let images;
        try { images = JSON.parse(box.dataset.bgImages); } catch (e) { return; }
        const base = box.dataset.bgBase || '';
        const seconds = parseInt(box.dataset.bgInterval, 10) || 0;
        if (!Array.isArray(images) || images.length < 2 || seconds <= 0) return;
        const urls = images.map(u => (u.startsWith('/') ? base + u : u));
        const first = box.querySelector('.ss-bg-layer');
        const second = document.createElement('div');
        second.className = 'ss-bg-layer';
        box.insertBefore(second, first.nextSibling);
        const layers = [first, second];
        let current = 0, shown = 0, timer = null;

        const dots = document.createElement('div');
        dots.className = 'ss-bg-dots ss-no-print';
        urls.forEach((_, i) => {
            const b = document.createElement('button');
            b.type = 'button';
            b.setAttribute('aria-label', 'Show background ' + (i + 1));
            b.addEventListener('click', () => { show(i); restart(); });
            dots.appendChild(b);
        });
        box.appendChild(dots);
        const markDot = () => dots.querySelectorAll('button').forEach((b, i) => b.classList.toggle('active', i === current));
        markDot();

        function show(index) {
            if (index === current) return;
            const url = urls[index];
            const img = new Image();
            img.onload = () => {   // swap only once the next image is loaded, so there is never a blank frame
                const next = layers[1 - shown];
                next.style.backgroundImage = 'url("' + url.replace(/"/g, '%22') + '")';
                next.classList.add('is-visible');
                layers[shown].classList.remove('is-visible');
                shown = 1 - shown;
                current = index;
                markDot();
            };
            img.src = url;
        }
        function restart() {
            clearInterval(timer);
            timer = setInterval(() => { if (!document.hidden) show((current + 1) % urls.length); }, seconds * 1000);
        }
        restart();
    });

    // ---------- Print ----------
    document.querySelectorAll('[data-print]').forEach(b => b.addEventListener('click', () => window.print()));

    // ---------- Charts (data supplied as JSON in <script type="application/json">) ----------
    const charts = [];
    function cssVar(name) { return getComputedStyle(document.documentElement).getPropertyValue(name).trim(); }
    function renderCharts() {
        if (typeof Chart === 'undefined') return;
        charts.forEach(c => c.destroy());
        charts.length = 0;
        const dark = document.documentElement.getAttribute('data-bs-theme') === 'dark';
        Chart.defaults.color = dark ? '#cbd5e1' : '#475569';
        Chart.defaults.borderColor = dark ? 'rgba(148,163,184,.15)' : 'rgba(148,163,184,.25)';
        Chart.defaults.font.family = cssVar('--bs-body-font-family');
        const palette = ['#2563eb', '#16a34a', '#f59e0b', '#7c3aed', '#0ea5e9', '#dc2626', '#14b8a6', '#e11d48', '#84cc16', '#6366f1', '#f97316', '#06b6d4', '#a855f7'];
        document.querySelectorAll('canvas[data-chart]').forEach(canvas => {
            const dataEl = document.getElementById(canvas.dataset.chart);
            if (!dataEl) return;
            const cfg = JSON.parse(dataEl.textContent);
            const type = cfg.type || 'bar';
            const datasets = cfg.datasets.map((d, i) => Object.assign({
                borderWidth: type === 'line' ? 3 : 0,
                borderRadius: type === 'bar' ? 8 : 0,
                tension: .35,
                fill: type === 'line',
                backgroundColor: (type === 'doughnut' || type === 'pie') ? palette : (type === 'line' ? 'rgba(37,99,235,.12)' : palette[i % palette.length]),
                borderColor: type === 'line' ? palette[i % palette.length] : undefined,
                pointRadius: type === 'line' ? 3 : undefined
            }, d));
            charts.push(new Chart(canvas, {
                type: type,
                data: { labels: cfg.labels, datasets: datasets },
                options: {
                    responsive: true, maintainAspectRatio: false,
                    plugins: { legend: { display: datasets.length > 1 || type === 'doughnut' || type === 'pie', position: 'bottom' } },
                    scales: (type === 'doughnut' || type === 'pie') ? {} : {
                        y: { beginAtZero: true, max: cfg.max || undefined, grid: { drawBorder: false } },
                        x: { grid: { display: false } }
                    },
                    cutout: type === 'doughnut' ? '68%' : undefined
                }
            }));
        });
    }
    renderCharts();
    document.addEventListener('ss:theme', renderCharts);
})();
