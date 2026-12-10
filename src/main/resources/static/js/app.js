const state = {
    logs: [],
    incidents: [],
    activeLogFilter: 'ALL',
    activeIncidentFilter: 'ALL',
    selectedIncidentId: null,
    hoveredIncidentId: null
};

const elements = {
    sseStatusBadge: document.getElementById('sseStatusBadge'),
    sseStatusText: document.getElementById('sseStatusText'),
    metricTotal: document.getElementById('metricTotal'),
    metricWarns: document.getElementById('metricWarns'),
    metricErrors: document.getElementById('metricErrors'),
    metricOpenIncidents: document.getElementById('metricOpenIncidents'),
    metricResolvedIncidents: document.getElementById('metricResolvedIncidents'),
    incidentsStrip: document.getElementById('incidentsStrip'),
    emptyIncidentsState: document.getElementById('emptyIncidentsState'),
    logFeedContainer: document.getElementById('logFeedContainer'),
    emptyState: document.getElementById('emptyState'),
    clearConsoleBtn: document.getElementById('clearConsoleBtn'),
    drawerBackdrop: document.getElementById('drawerBackdrop'),
    inspectorDrawer: document.getElementById('inspectorDrawer'),
    drawerIncidentId: document.getElementById('drawerIncidentId'),
    drawerStatusBadge: document.getElementById('drawerStatusBadge'),
    drawerSeverityBadge: document.getElementById('drawerSeverityBadge'),
    drawerResolveBtn: document.getElementById('drawerResolveBtn'),
    closeDrawerBtn: document.getElementById('closeDrawerBtn'),
    drawerService: document.getElementById('drawerService'),
    drawerTeam: document.getElementById('drawerTeam'),
    drawerEmail: document.getElementById('drawerEmail'),
    drawerBurstMeta: document.getElementById('drawerBurstMeta'),
    drawerLogCountBadge: document.getElementById('drawerLogCountBadge'),
    drawerAssociatedLogs: document.getElementById('drawerAssociatedLogs'),
    drawerAiMarkdown: document.getElementById('drawerAiMarkdown')
};

function connectToLogStream() {
    const logSource = new EventSource('/api/logs/stream');

    logSource.onopen = () => {
        elements.sseStatusBadge.classList.add('connected');
        elements.sseStatusText.textContent = 'LIVE • SINK ACTIVO';
    };

    logSource.onmessage = (event) => {
        const logData = JSON.parse(event.data);
        const normalizedLevel = (logData.level || 'INFO').toUpperCase();
        const isCriticalOrWarn = normalizedLevel === 'ERROR' || normalizedLevel === 'WARN';

        state.logs.unshift({
            ...logData,
            level: normalizedLevel,
            pendingIncident: isCriticalOrWarn,
            linkedIncidentId: null
        });

        updateStats();
        renderTimeline();
    };

    logSource.onerror = () => {
        elements.sseStatusBadge.classList.remove('connected');
        elements.sseStatusText.textContent = 'RECONECTANDO...';
    };
}

function connectToIncidentAiStream() {
    const aiSource = new EventSource('/api/incidents/stream');

    aiSource.onmessage = async (event) => {
        if (!event.data) return;
        try {
            const incident = JSON.parse(event.data);
            linkPendingLogsToIncident(incident);
            upsertIncident(incident);
            updateStats();
            renderIncidentsStrip();
            renderTimeline();
        } catch (err) {
            await fetchSavedIncidentsFromDb();
        }
    };
}

function linkPendingLogsToIncident(incident) {
    let remainingToLink = incident.errorCount || 5;
    const linkedLogs = [];

    for (let i = state.logs.length - 1; i >= 0; i--) {
        const logItem = state.logs[i];
        if (logItem.pendingIncident && !logItem.linkedIncidentId && remainingToLink > 0) {
            logItem.pendingIncident = false;
            logItem.linkedIncidentId = incident.id;
            linkedLogs.push(logItem);
            remainingToLink -= 1;
        }
    }

    incident.associatedLogs = linkedLogs;
}

function upsertIncident(incident) {
    const existingIdx = state.incidents.findIndex((i) => i.id === incident.id);
    if (existingIdx >= 0) {
        const previousLogs = state.incidents[existingIdx].associatedLogs;
        state.incidents[existingIdx] = {
            ...incident,
            associatedLogs: incident.associatedLogs?.length ? incident.associatedLogs : previousLogs
        };
    } else {
        state.incidents.unshift(incident);
    }

    if (state.selectedIncidentId === incident.id) {
        openInspectorDrawer(incident.id);
    }
}

async function fetchSavedIncidentsFromDb() {
    try {
        const response = await fetch('/api/incidents');
        if (!response.ok) return;
        const data = await response.json();
        data.forEach((inc) => upsertIncident(inc));
        updateStats();
        renderIncidentsStrip();
        renderTimeline();
    } catch (error) {
        console.error('Error cargando incidentes de H2:', error);
    }
}

async function resolveIncidentById(incidentId) {
    try {
        const response = await fetch(`/api/incidents/${incidentId}/resolve`, {
            method: 'PATCH'
        });
        if (response.ok) {
            const updatedIncident = await response.json();
            upsertIncident(updatedIncident);
            updateStats();
            renderIncidentsStrip();
            renderTimeline();
        }
    } catch (error) {
        console.error('Error al resolver incidente:', error);
    }
}

function updateStats() {
    elements.metricTotal.textContent = state.logs.length;
    elements.metricWarns.textContent = state.logs.filter((l) => l.level === 'WARN').length;
    elements.metricErrors.textContent = state.logs.filter((l) => l.level === 'ERROR').length;
    elements.metricOpenIncidents.textContent = state.incidents.filter((i) => i.status === 'OPEN').length;
    elements.metricResolvedIncidents.textContent = state.incidents.filter((i) => i.status === 'RESOLVED').length;
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text ?? '';
    return div.innerHTML;
}

function renderMarkdown(markdownText) {
    if (!markdownText) return '';

    const escaped = escapeHtml(markdownText);
    const lines = escaped.split('\n');
    const htmlParts = [];
    let inUl = false;
    let inOl = false;

    const closeLists = () => {
        if (inUl) {
            htmlParts.push('</ul>');
            inUl = false;
        }
        if (inOl) {
            htmlParts.push('</ol>');
            inOl = false;
        }
    };

    const formatInline = (line) =>
        line
            .replace(/`([^`]+)`/g, '<code>$1</code>')
            .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
            .replace(/\*([^*]+)\*/g, '<em>$1</em>');

    for (const rawLine of lines) {
        const line = rawLine.trim();

        if (!line) {
            closeLists();
            continue;
        }

        if (line.startsWith('### ')) {
            closeLists();
            htmlParts.push(`<h3>${formatInline(line.slice(4))}</h3>`);
        } else if (line.startsWith('## ')) {
            closeLists();
            htmlParts.push(`<h2>${formatInline(line.slice(3))}</h2>`);
        } else if (line.startsWith('# ')) {
            closeLists();
            htmlParts.push(`<h1>${formatInline(line.slice(2))}</h1>`);
        } else if (line.startsWith('- ') || line.startsWith('* ')) {
            if (inOl) {
                htmlParts.push('</ol>');
                inOl = false;
            }
            if (!inUl) {
                htmlParts.push('<ul>');
                inUl = true;
            }
            htmlParts.push(`<li>${formatInline(line.slice(2))}</li>`);
        } else if (/^\d+\.\s+/.test(line)) {
            if (inUl) {
                htmlParts.push('</ul>');
                inUl = false;
            }
            if (!inOl) {
                htmlParts.push('<ol>');
                inOl = true;
            }
            htmlParts.push(`<li>${formatInline(line.replace(/^\d+\.\s+/, ''))}</li>`);
        } else {
            closeLists();
            htmlParts.push(`<p>${formatInline(line)}</p>`);
        }
    }

    closeLists();
    return htmlParts.join('');
}

function renderIncidentsStrip() {
    const filtered = state.incidents.filter(
        (inc) => state.activeIncidentFilter === 'ALL' || inc.status === state.activeIncidentFilter
    );

    if (filtered.length === 0) {
        elements.incidentsStrip.innerHTML = '';
        elements.incidentsStrip.appendChild(elements.emptyIncidentsState);
        return;
    }

    elements.incidentsStrip.innerHTML = filtered
        .map((inc) => {
            const isSelected = state.selectedIncidentId === inc.id ? 'selected' : '';
            const time = inc.detectedAt ? new Date(inc.detectedAt).toLocaleTimeString() : '';

            return `
                <article class="cluster-card status-${escapeHtml(inc.status)} ${isSelected}" data-incident-id="${inc.id}">
                    <div class="cluster-top">
                        <div class="cluster-id-group">
                            <span class="cluster-id">#${escapeHtml(String(inc.id))}</span>
                            <span class="cluster-service">${escapeHtml(inc.serviceName)}</span>
                        </div>
                        <span class="status-tag ${escapeHtml(inc.status)}">${escapeHtml(inc.status)}</span>
                    </div>
                    <div class="cluster-sample">${escapeHtml(inc.sampleMessage)}</div>
                    <div class="cluster-bottom">
                        <span>${escapeHtml(String(inc.errorCount))} logs • ${escapeHtml(inc.teamOwner)} (${escapeHtml(time)})</span>
                        <span class="inspect-cta">Inspeccionar IA →</span>
                    </div>
                </article>
            `;
        })
        .join('');

    document.querySelectorAll('.cluster-card').forEach((card) => {
        const id = Number(card.getAttribute('data-incident-id'));
        card.addEventListener('click', () => openInspectorDrawer(id));
        card.addEventListener('mouseenter', () => {
            state.hoveredIncidentId = id;
            highlightLinkedRows(id);
        });
        card.addEventListener('mouseleave', () => {
            state.hoveredIncidentId = null;
            highlightLinkedRows(null);
        });
    });
}

function highlightLinkedRows(incidentId) {
    document.querySelectorAll('.timeline-row').forEach((row) => {
        const rowIncId = Number(row.getAttribute('data-linked-incident'));
        if (incidentId && rowIncId === incidentId) {
            row.classList.add('highlighted-row');
        } else {
            row.classList.remove('highlighted-row');
        }
    });
}

function renderCorrelationChip(logItem) {
    if (logItem.linkedIncidentId) {
        const linkedInc = state.incidents.find((i) => i.id === logItem.linkedIncidentId);
        const resolvedClass = linkedInc && linkedInc.status === 'RESOLVED' ? 'resolved' : '';
        const statusLabel = linkedInc && linkedInc.status === 'RESOLVED' ? '✓' : '🤖';
        return `
            <button type="button" class="corr-chip corr-linked ${resolvedClass}" data-open-incident="${logItem.linkedIncidentId}">
                ${statusLabel} Incidente #${escapeHtml(String(logItem.linkedIncidentId))} • Ver IA →
            </button>
        `;
    }

    if (logItem.pendingIncident) {
        return `<span class="corr-chip corr-pending">⏳ Ventana 5s • Analizando...</span>`;
    }

    return `<span class="corr-chip corr-normal">Flujo normal</span>`;
}

function renderTimeline() {
    const filtered = state.logs.filter(
        (item) => state.activeLogFilter === 'ALL' || item.level === state.activeLogFilter
    );

    if (filtered.length === 0) {
        elements.logFeedContainer.innerHTML = '';
        elements.logFeedContainer.appendChild(elements.emptyState);
        return;
    }

    elements.logFeedContainer.innerHTML = filtered
        .map((item) => {
            const time = item.createdAt
                ? new Date(item.createdAt).toLocaleTimeString()
                : new Date().toLocaleTimeString();

            const linkedAttr = item.linkedIncidentId ? `data-linked-incident="${item.linkedIncidentId}"` : '';

            return `
                <div class="timeline-row" ${linkedAttr}>
                    <span class="cell-time">${escapeHtml(time)}</span>
                    <span class="level-pill ${escapeHtml(item.level)}">${escapeHtml(item.level)}</span>
                    <span class="cell-service" title="${escapeHtml(item.serviceName)}">${escapeHtml(item.serviceName)}</span>
                    <span class="cell-http">HTTP ${escapeHtml(String(item.httpStatus))} • ${escapeHtml(String(item.latencyMs))}ms</span>
                    <span class="cell-msg" title="${escapeHtml(item.message)}">${escapeHtml(item.message)}</span>
                    <div class="cell-correlation">${renderCorrelationChip(item)}</div>
                </div>
            `;
        })
        .join('');

    document.querySelectorAll('[data-open-incident]').forEach((btn) => {
        btn.addEventListener('click', (e) => {
            e.stopPropagation();
            const id = Number(btn.getAttribute('data-open-incident'));
            openInspectorDrawer(id);
        });
    });
}

function openInspectorDrawer(incidentId) {
    const incident = state.incidents.find((i) => i.id === incidentId);
    if (!incident) return;

    state.selectedIncidentId = incidentId;
    renderIncidentsStrip();

    elements.drawerIncidentId.textContent = `INCIDENTE #${incident.id}`;
    elements.drawerStatusBadge.textContent = incident.status;
    elements.drawerStatusBadge.className = `status-tag ${incident.status}`;
    elements.drawerSeverityBadge.textContent = incident.severity;
    elements.drawerService.textContent = incident.serviceName;
    elements.drawerTeam.textContent = incident.teamOwner;
    elements.drawerEmail.textContent = incident.onCallEmail;
    elements.drawerBurstMeta.textContent = `${incident.errorCount} eventos • Máx ${incident.maxLatencyMs}ms`;

    if (incident.status === 'OPEN') {
        elements.drawerResolveBtn.classList.remove('hidden');
        elements.drawerResolveBtn.onclick = () => resolveIncidentById(incident.id);
    } else {
        elements.drawerResolveBtn.classList.add('hidden');
    }

    const associatedLogs =
        incident.associatedLogs && incident.associatedLogs.length > 0
            ? incident.associatedLogs
            : [
                  {
                      serviceName: incident.serviceName,
                      level: incident.severity === 'CRITICAL' ? 'ERROR' : 'WARN',
                      httpStatus: '-',
                      latencyMs: incident.maxLatencyMs,
                      message: incident.sampleMessage
                  }
              ];

    elements.drawerLogCountBadge.textContent = `${associatedLogs.length} evento(s) vinculado(s)`;
    elements.drawerAssociatedLogs.innerHTML = associatedLogs
        .map(
            (log) => `
            <div class="assoc-log-item">
                <div class="assoc-log-head">
                    <span><strong>${escapeHtml(log.level)}</strong> • ${escapeHtml(log.serviceName)}</span>
                    <span>HTTP ${escapeHtml(String(log.httpStatus))} • ${escapeHtml(String(log.latencyMs))}ms</span>
                </div>
                <div class="assoc-log-msg">${escapeHtml(log.message)}</div>
            </div>
        `
        )
        .join('');

    elements.drawerAiMarkdown.innerHTML = renderMarkdown(incident.aiDiagnosis);

    elements.drawerBackdrop.classList.remove('hidden');
    elements.inspectorDrawer.classList.remove('hidden');
}

function closeInspectorDrawer() {
    state.selectedIncidentId = null;
    elements.drawerBackdrop.classList.add('hidden');
    elements.inspectorDrawer.classList.add('hidden');
    renderIncidentsStrip();
}

elements.closeDrawerBtn.addEventListener('click', closeInspectorDrawer);
elements.drawerBackdrop.addEventListener('click', closeInspectorDrawer);
document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') closeInspectorDrawer();
});

document.querySelectorAll('.log-filter-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.log-filter-btn').forEach((b) => b.classList.remove('active'));
        btn.classList.add('active');
        state.activeLogFilter = btn.getAttribute('data-filter');
        renderTimeline();
    });
});

document.querySelectorAll('#incidentFilters .seg-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('#incidentFilters .seg-btn').forEach((b) => b.classList.remove('active'));
        btn.classList.add('active');
        state.activeIncidentFilter = btn.getAttribute('data-status');
        renderIncidentsStrip();
    });
});

elements.clearConsoleBtn.addEventListener('click', () => {
    state.logs = [];
    updateStats();
    renderTimeline();
});

fetchSavedIncidentsFromDb();
connectToLogStream();
connectToIncidentAiStream();
