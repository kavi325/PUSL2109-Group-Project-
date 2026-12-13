import { useEffect, useRef, useState } from 'react';
import { DEMO_IDS, EVENT_META } from '../../constants/passportEvents.js';
import {
    extractApiError,
    getPartHistory,
} from '../../services/passportApi.js';

const demoPartId = DEMO_IDS.demoPartId || DEMO_IDS.ramPartId;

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

function stageLabel(eventType) {
    const stage = EVENT_META[eventType]?.stage || 'other';
    return stage === 'other' ? 'Other' : stage;
}

export default function PartHistoryPanel({ initialPartId }) {
    const [partId, setPartId] = useState(initialPartId || '');
    const [events, setEvents] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const latestRequest = useRef(0);

    async function loadHistory(value) {
        const requestedPartId = value.trim();
        if (!requestedPartId) {
            setEvents([]);
            setError(null);
            return;
        }

        const requestId = ++latestRequest.current;
        setPartId(requestedPartId);
        setLoading(true);
        setError(null);

        try {
            const result = await getPartHistory(requestedPartId);
            if (requestId !== latestRequest.current) return;

            const chronologicalEvents = Array.isArray(result)
                ? [...result].sort(
                    (left, right) => new Date(left.occurredAt) - new Date(right.occurredAt),
                )
                : [];
            setEvents(chronologicalEvents);
        } catch (requestError) {
            if (requestId !== latestRequest.current) return;
            setEvents([]);
            setError(extractApiError(requestError));
        } finally {
            if (requestId === latestRequest.current) setLoading(false);
        }
    }

    useEffect(() => {
        if (initialPartId) {
            loadHistory(initialPartId);
        } else {
            latestRequest.current += 1;
            setPartId('');
            setEvents([]);
            setError(null);
            setLoading(false);
        }

        return () => {
            latestRequest.current += 1;
        };
    }, [initialPartId]);

    function handleSubmit(event) {
        event.preventDefault();
        loadHistory(partId);
    }

    function handleDemoFill() {
        setPartId(demoPartId);
        loadHistory(demoPartId);
    }

    return (
        <section className="passport-page pp-panel" aria-labelledby="pp-part-history-title">
            <header>
                <p className="pp-eyebrow">Harvested component</p>
                <h2 className="pp-panel-title" id="pp-part-history-title">Part history</h2>
                <p className="pp-panel-subtitle">
                    Follow a part through the devices and lifecycle events it has been associated with.
                </p>
            </header>

            <form className="pp-history-form" onSubmit={handleSubmit}>
                <label className="pp-field">
                    <span className="pp-field-label">Part ID</span>
                    <input
                        className="pp-input"
                        type="text"
                        value={partId}
                        onChange={(event) => setPartId(event.target.value)}
                        placeholder="Enter a part UUID"
                    />
                </label>
                <button className="pp-button" type="submit" disabled={loading || !partId.trim()}>
                    {loading ? 'Looking up…' : 'Look up history'}
                </button>
            </form>

            <div className="pp-history-actions">
                <button
                    className="pp-button pp-button-secondary"
                    type="button"
                    onClick={handleDemoFill}
                    disabled={loading || !demoPartId}
                >
                    Use demo part
                </button>
            </div>

            {loading && <div className="pp-empty-state" role="status">Loading part history…</div>}
            {!loading && error && (
                <div className="pp-alert pp-alert-error" role="alert">
                    {error.status === 404
                        ? 'No history was found for this part. Check the Part ID and try again.'
                        : error.message}
                </div>
            )}
            {!loading && !error && events.length === 0 && (
                <div className="pp-empty-state">
                    {partId ? 'No history events are available for this part.' : 'Enter a Part ID or use the demo part to view its history.'}
                </div>
            )}
            {!loading && !error && events.length > 0 && (
                <div className="pp-history-list">
                    {events.map((event) => (
                        <article className="pp-part-card" key={event.id || `${event.deviceId}-${event.eventType}-${event.occurredAt}`}>
                            <div className="pp-part-card-header">
                                <span className={`pp-stage-badge ${stageClass(event.eventType)}`}>
                                    {stageLabel(event.eventType)}
                                </span>
                                <span className="pp-part-device">Device: {event.deviceId || 'Unavailable'}</span>
                            </div>
                            <p className="pp-part-description">
                                {event.description || 'No description provided.'}
                            </p>
                            <div className="pp-part-meta">
                                <time dateTime={event.occurredAt || undefined}>
                                    {formatDate(event.occurredAt)}
                                </time>
                                <span>Source: {event.source || 'Not specified'}</span>
                            </div>
                        </article>
                    ))}
                </div>
            )}
        </section>
    );
}
