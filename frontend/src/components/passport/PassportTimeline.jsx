import { EVENT_META, PASSPORT_EVENT_TYPES } from '../../constants/passportEvents.js';

function formatDate(value) {
    if (!value) return 'Date unavailable';

    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return 'Date unavailable';

    return new Intl.DateTimeFormat(undefined, {
        dateStyle: 'medium',
        timeStyle: 'short',
    }).format(date);
}

function stageClass(eventType) {
    const stage = EVENT_META[eventType]?.stage || 'other';
    return `pp-stage-${stage}`;
}

function eventLabel(eventType) {
    return EVENT_META[eventType]?.label || eventType.replace(/_/g, ' ').toLowerCase();
}

export default function PassportTimeline({
    timeline,
    selectedEventType,
    onFilterChange,
    onSelectPart,
    loading,
}) {
    const events = Array.isArray(timeline?.events)
        ? [...timeline.events].sort(
            (left, right) => new Date(left.occurredAt) - new Date(right.occurredAt),
        )
        : [];
    const isFiltered = Boolean(selectedEventType);

    return (
        <section className="passport-page pp-panel" aria-label="Digital product passport timeline">
            {loading ? (
                <div className="pp-empty-state" role="status">Loading passport timeline…</div>
            ) : !timeline ? (
                <div className="pp-empty-state">No passport information is available.</div>
            ) : (
                <>
                    <header className="pp-header">
                        <div>
                            <p className="pp-eyebrow">Digital product passport</p>
                            <h1 className="pp-title">Lifecycle timeline</h1>
                        </div>
                        <div className={`pp-status ${timeline.closed ? 'pp-status-closed' : 'pp-status-active'}`}>
                            {timeline.closed ? 'CLOSED' : 'ACTIVE'}
                        </div>
                    </header>

                    <div className="pp-summary-grid">
                        <div className="pp-summary-card">
                            <span className="pp-summary-label">Passport ID</span>
                            <span className="pp-summary-value">{timeline.passportId || 'Unavailable'}</span>
                        </div>
                        <div className="pp-summary-card">
                            <span className="pp-summary-label">Device ID</span>
                            <span className="pp-summary-value">{timeline.deviceId || 'Unavailable'}</span>
                        </div>
                        <div className="pp-summary-card">
                            <span className="pp-summary-label">Created</span>
                            <span className="pp-summary-value">{formatDate(timeline.createdAt)}</span>
                        </div>
                        <div className="pp-summary-card">
                            <span className="pp-summary-label">Total events</span>
                            <span className="pp-summary-value">{timeline.totalEvents ?? events.length}</span>
                        </div>
                    </div>

                    <div className="pp-section-heading">
                        <div>
                            <h2 className="pp-panel-title">Passport events</h2>
                            <p className="pp-panel-subtitle">A chronological record of this device’s lifecycle.</p>
                        </div>
                        <span className="pp-immutable">Immutable / Append-Only</span>
                    </div>

                    <label className="pp-field pp-filter">
                        <span className="pp-field-label">Filter by event type</span>
                        <select
                            className="pp-select"
                            value={selectedEventType || ''}
                            onChange={(event) => onFilterChange?.(event.target.value)}
                        >
                            <option value="">All event types</option>
                            {PASSPORT_EVENT_TYPES.map((eventType) => (
                                <option key={eventType} value={eventType}>
                                    {eventLabel(eventType)}
                                </option>
                            ))}
                        </select>
                    </label>

                    {events.length === 0 ? (
                        <div className="pp-empty-state">
                            {isFiltered
                                ? 'No events match this event type filter.'
                                : 'No lifecycle events have been recorded yet.'}
                        </div>
                    ) : (
                        <ol className="pp-timeline">
                            {events.map((event) => (
                                <li className="pp-timeline-item" key={event.id || `${event.eventType}-${event.occurredAt}`}>
                                    <span className={`pp-timeline-dot ${stageClass(event.eventType)}`} aria-hidden="true" />
                                    <article className="pp-event-card">
                                        <div className="pp-event-heading">
                                            <span className={`pp-stage-badge ${stageClass(event.eventType)}`}>
                                                {eventLabel(event.eventType)}
                                            </span>
                                            <time className="pp-event-time" dateTime={event.occurredAt || undefined}>
                                                {formatDate(event.occurredAt)}
                                            </time>
                                        </div>
                                        <p className="pp-event-description">
                                            {event.description || 'No description provided.'}
                                        </p>
                                        <div className="pp-event-details">
                                            <span>Source: <strong>{event.source || 'Not specified'}</strong></span>
                                            {event.actorId && (
                                                <span>Actor: <strong>{event.actorId}</strong></span>
                                            )}
                                            {event.partId && (
                                                <button
                                                    className="pp-part-chip"
                                                    type="button"
                                                    onClick={() => onSelectPart?.(event.partId)}
                                                    aria-label={`View history for part ${event.partId}`}
                                                >
                                                    Part ID: {event.partId}
                                                </button>
                                            )}
                                        </div>
                                    </article>
                                </li>
                            ))}
                        </ol>
                    )}
                </>
            )}
        </section>
    );
}
