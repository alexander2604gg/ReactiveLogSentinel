const SUMAX_BANCOS_PHASES = [
    {
        theme: 'theme-blue',
        tag: 'PILAR 01 • CORE FINANCIERO & LIDERAZGO',
        title: 'Operaciones Financieras, Detracciones y Retenciones',
        desc: 'Lideré técnicamente a un equipo de 4 desarrolladores en la construcción de Sumax Bancos: gestión de cuentas corrientes, solicitudes de pago, movimientos bancarios y procesos tributarios de detracción y retención para comercio exterior.',
        pills: ['Liderazgo (4 Devs)', 'Cuentas Corrientes', 'Detracciones & Retenciones', 'Java & Spring Boot'],
        visual: `
            <div class="flow-diagram-cards">
                <div class="fd-card">
                    <span class="fd-emoji">👥</span>
                    <span class="fd-name">Equipo 4 Devs</span>
                    <span class="fd-sub">Liderazgo Técnico</span>
                </div>
                <span class="fd-arrow">──►</span>
                <div class="fd-card fd-active">
                    <span class="fd-emoji">🏦</span>
                    <span class="fd-name">Sumax Bancos</span>
                    <span class="fd-sub">Pagos &amp; Cuentas</span>
                </div>
                <span class="fd-arrow">──►</span>
                <div class="fd-card">
                    <span class="fd-emoji">📑</span>
                    <span class="fd-name">Detracción / Retención</span>
                    <span class="fd-sub">Comercio Exterior</span>
                </div>
            </div>
        `
    },
    {
        theme: 'theme-amber',
        tag: 'PILAR 02 • COMUNICACIÓN ENTRE MICROSERVICIOS',
        title: 'Integración con Ventas, Compras y Sistema Contable',
        desc: 'Diseñé y mejoré el flujo de comunicación entre Sumax Bancos y los demás módulos del ERP: recepción de operaciones desde Ventas y Compras (vía OpenFeign y colas AWS SQS) y envío automático hacia el Sistema Contable.',
        pills: ['OpenFeign', 'AWS SQS', 'Spring Cloud', 'Trazabilidad Contable'],
        visual: `
            <div class="flow-diagram-cards">
                <div class="fd-card">
                    <span class="fd-emoji">🛒</span>
                    <span class="fd-name">Ventas &amp; Compras</span>
                    <span class="fd-sub">Módulos ERP</span>
                </div>
                <span class="fd-arrow">──►</span>
                <div class="fd-card fd-active">
                    <span class="fd-emoji">📨</span>
                    <span class="fd-name">Feign + AWS SQS</span>
                    <span class="fd-sub">Ingesta en Bancos</span>
                </div>
                <span class="fd-arrow">──►</span>
                <div class="fd-card">
                    <span class="fd-emoji">📊</span>
                    <span class="fd-name">Contabilidad</span>
                    <span class="fd-sub">Asientos &amp; Saldos</span>
                </div>
            </div>
        `
    },
    {
        theme: 'theme-emerald',
        tag: 'PILAR 03 • TIEMPO REAL & ALTA CONCURRENCIA',
        title: 'Saldos en Tiempo Real (AppSync) y Bloqueos en Redis',
        desc: 'Implementé la actualización instantánea de saldos de cuentas corrientes mediante AWS AppSync (eliminando recargas de página) y creé un módulo reutilizable de bloqueo distribuido con Redis para proteger pagos concurrentes.',
        pills: ['AWS AppSync', 'Redis Distributed Lock', 'Tiempo Real', 'Consistencia Bancaria'],
        visual: `
            <div class="flow-diagram-cards">
                <div class="fd-card">
                    <span class="fd-emoji">🔒</span>
                    <span class="fd-name">Redis Lock</span>
                    <span class="fd-sub">Pago Concurrente</span>
                </div>
                <span class="fd-arrow">──►</span>
                <div class="fd-card fd-active">
                    <span class="fd-emoji">⚡</span>
                    <span class="fd-name">AWS AppSync</span>
                    <span class="fd-sub">Evento en Vivo</span>
                </div>
                <span class="fd-arrow">──►</span>
                <div class="fd-card">
                    <span class="fd-emoji">💻</span>
                    <span class="fd-name">Saldo Actualizado</span>
                    <span class="fd-sub">0 Recargas UI</span>
                </div>
            </div>
        `
    },
    {
        theme: 'theme-coral',
        tag: 'PILAR 04 • RENDIMIENTO & CALIDAD DE SOFTWARE',
        title: 'Optimización (-60% Tiempo) y Cobertura Unitaria al 90%',
        desc: 'Reduje hasta en un 60% los tiempos de respuesta en operaciones financieras, inserciones masivas y solicitudes de pago (usando patrones Strategy/Factory y concurrencia), y elevé los tests unitarios del 10% al 90% con JUnit, Mockito y SonarQube.',
        pills: ['-60% Tiempo Respuesta', '10% → 90% Unit Tests', 'Strategy / Factory', 'SonarQube'],
        visual: `
            <div class="flow-diagram-cards">
                <div class="fd-card">
                    <span class="fd-emoji">⚙️</span>
                    <span class="fd-name">Strategy / Factory</span>
                    <span class="fd-sub">+ Concurrencia</span>
                </div>
                <span class="fd-arrow">──►</span>
                <div class="fd-card fd-active">
                    <span class="fd-emoji">🚀</span>
                    <span class="fd-name">-60% Tiempo</span>
                    <span class="fd-sub">Pagos &amp; Masivos</span>
                </div>
                <span class="fd-arrow">──►</span>
                <div class="fd-card">
                    <span class="fd-emoji">🛡️</span>
                    <span class="fd-name">90% Coverage</span>
                    <span class="fd-sub">SonarQube &amp; JUnit</span>
                </div>
            </div>
        `
    }
];

function selectProjectPhase(index) {
    const phase = SUMAX_BANCOS_PHASES[index];
    if (!phase) return;

    document.querySelectorAll('.phase-node').forEach((btn, idx) => {
        btn.classList.toggle('active', idx === index);
    });

    const detailBox = document.getElementById('phaseDetailBox');
    detailBox.className = `phase-detail-box ${phase.theme}`;

    document.getElementById('phaseDetailTag').textContent = phase.tag;
    document.getElementById('phaseDetailTitle').textContent = phase.title;
    document.getElementById('phaseDetailDesc').textContent = phase.desc;
    document.getElementById('phaseDetailPills').innerHTML = phase.pills
        .map((p) => `<span class="light-tech-pill">${p}</span>`)
        .join('');
    document.getElementById('phaseDetailVisual').innerHTML = phase.visual;
}

function setupPhaseNodes() {
    document.querySelectorAll('.phase-node').forEach((btn) => {
        btn.addEventListener('click', () => {
            const idx = Number(btn.getAttribute('data-phase'));
            selectProjectPhase(idx);
        });
    });
}

function setupStackLogos() {
    const nameEl = document.getElementById('spotlightName');
    const usageEl = document.getElementById('spotlightUsage');

    document.querySelectorAll('.logo-tile').forEach((tile) => {
        const activate = () => {
            document.querySelectorAll('.logo-tile').forEach((t) => t.classList.remove('active-tile'));
            tile.classList.add('active-tile');
            nameEl.textContent = tile.getAttribute('data-name');
            usageEl.textContent = tile.getAttribute('data-desc');
        };

        tile.addEventListener('mouseenter', activate);
        tile.addEventListener('click', activate);
    });
}

function setupExpandableProjects() {
    document.querySelectorAll('[data-expand]').forEach((btn) => {
        btn.addEventListener('click', () => {
            const targetId = btn.getAttribute('data-expand');
            const box = document.getElementById(targetId);
            if (!box) return;

            const isHidden = box.classList.contains('hidden');
            box.classList.toggle('hidden', !isHidden);
            btn.querySelector('span').textContent = isHidden
                ? '− Ocultar decisiones arquitectónicas'
                : '+ Ver decisiones arquitectónicas';
        });
    });
}

function setupEmailCopyButtons() {
    const heroBtn = document.getElementById('copyEmailHeroBtn');
    const heroText = document.getElementById('copyEmailHeroText');
    const navBtn = document.getElementById('copyEmailNavBtn');

    const copyEmail = async (email, labelElement, defaultText) => {
        try {
            await navigator.clipboard.writeText(email);
            labelElement.textContent = '✓ Correo copiado';
            setTimeout(() => {
                labelElement.textContent = defaultText;
            }, 2000);
        } catch {
            window.location.href = `mailto:${email}`;
        }
    };

    if (heroBtn) {
        heroBtn.addEventListener('click', () =>
            copyEmail('alexandersaul2604@gmail.com', heroText, 'alexandersaul2604@gmail.com')
        );
    }

    if (navBtn) {
        navBtn.addEventListener('click', () =>
            copyEmail('alexandersaul2604@gmail.com', navBtn, '✉ Contactar')
        );
    }
}

document.addEventListener('DOMContentLoaded', () => {
    setupPhaseNodes();
    selectProjectPhase(0);
    setupStackLogos();
    setupExpandableProjects();
    setupEmailCopyButtons();
});
