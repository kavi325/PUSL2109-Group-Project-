import { useState } from 'react';
import {
    EVENT_META,
    PART_REQUIRED_EVENT_TYPES,
    PASSPORT_EVENT_TYPES,
} from '../../constants/passportEvents.js';
import {
    appendPassportEvent,
    extractApiError,
} from '../../services/passportApi.js';

const UUID_PATTERN = '[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}';

export default function AppendEventForm({ deviceId, isClosed, onEventAppended }) {
    const [eventType, setEventType] = useState(PASSPORT_EVENT_TYPES[0]);
    const [partId, setPartId] = useState('');
    const [actorId, setActorId] = useState('');
    const [source, setSource] = useState('passport-ui');
    const [description, setDescription] = useState('');
    const [submitting, setSubmitting] = useState(false);
    const [errorMessage, setErrorMessage] = useState('');
    const [successMessage, setSuccessMessage] = useState('');
    const partRequired = PART_REQUIRED_EVENT_TYPES.includes(eventType);

    async function handleSubmit(event) {
        event.preventDefault();
        if (isClosed || submitting) return;

        setErrorMessage('');
        setSuccessMessage('');
        setSubmitting(true);

        const payload = {
            eventType,
            partId: partId.trim() || null,
            actorId: actorId.trim() || null,
            source: source.trim() || null,
            description: description.trim() || null,
        };

        let newEvent;
        try {
            newEvent = await appendPassportEvent(deviceId, payload);
        } catch (error) {
            setErrorMessage(extractApiError(error).message);
            setSubmitting(false);
            return;
        }

        setPartId('');
        setActorId('');
        setSource('passport-ui');
        setDescription('');
        setSuccessMessage('Passport event appended successfully.');
        setSubmitting(false);
        onEventAppended?.(newEvent);
    }

    return (
        <section className="passport-page pp-panel" aria-labelledby="pp-append-event-title">
            <header className="pp-header">
                <div>
                    <p className="pp-eyebrow">Passport activity</p>
                    <h2 className="pp-panel-title" id="pp-append-event-title">Append an event</h2>
                    <p className="pp-panel-subtitle">New events are added to the immutable audit log.</p>
                </div>
                <span className="pp-immutable">Append-only log</span>
            </header>

            {isClosed && (
                <div className="pp-alert pp-alert-notice" role="status">
                    This passport is CLOSED and cannot accept new events.
                </div>
            )}
            {errorMessage && <div className="pp-alert pp-alert-error" role="alert">{errorMessage}</div>}
            {successMessage && <div className="pp-alert pp-alert-success" role="status">{successMessage}</div>}

            <form onSubmit={handleSubmit}>
                <div className="pp-form-grid">
                    <label className="pp-field">
                        <span className="pp-field-label">Event type</span>
                        <select
                            className="pp-select"
                            value={eventType}
                            onChange={(event) => setEventType(event.target.value)}
                            disabled={isClosed || submitting}
                        >
                            {PASSPORT_EVENT_TYPES.map((type) => (
                                <option key={type} value={type}>
                                    {EVENT_META[type]?.label || type.replace(/_/g, ' ')}
                                </option>
                            ))}
                        </select>
                    </label>

                    <label className="pp-field">
                        <span className="pp-field-label">
                            Part ID {partRequired && <span className="pp-required">(required)</span>}
                        </span>
                        <input
                            className="pp-input"
                            type="text"
                            value={partId}
                            onChange={(event) => setPartId(event.target.value)}
                            placeholder="xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
                            pattern={UUID_PATTERN}
                            title="Enter a valid UUID."
                            required={partRequired}
                            disabled={isClosed || submitting}
                        />
                    </label>

                    <label className="pp-field">
                        <span className="pp-field-label">Actor ID (optional)</span>
                        <input
                            className="pp-input"
                            type="text"
                            value={actorId}
                            onChange={(event) => setActorId(event.target.value)}
                            placeholder="Actor UUID"
                            pattern={UUID_PATTERN}
                            title="Enter a valid UUID."
                            disabled={isClosed || submitting}
                        />
                    </label>

                    <label className="pp-field">
                        <span className="pp-field-label">Source (optional)</span>
                        <input
                            className="pp-input"
                            type="text"
                            value={source}
                            onChange={(event) => setSource(event.target.value)}
                            maxLength={30}
                            placeholder="passport-ui"
                            disabled={isClosed || submitting}
                        />
                    </label>

                    <label className="pp-field pp-field-full">
                        <span className="pp-field-heading">
                            <span className="pp-field-label">Description</span>
                            <span className="pp-character-count">{description.length}/500</span>
                        </span>
                        <textarea
                            className="pp-textarea"
                            value={description}
                            onChange={(event) => setDescription(event.target.value)}
                            maxLength={500}
                            rows={4}
                            placeholder="Describe what happened..."
                            disabled={isClosed || submitting}
                        />
                    </label>
                </div>

                <div className="pp-form-actions">
                    <span className="pp-panel-subtitle">Events cannot be edited or deleted after submission.</span>
                    <button className="pp-button" type="submit" disabled={isClosed || submitting}>
                        {submitting ? 'Appending…' : 'Append event'}
                    </button>
                </div>
            </form>
        </section>
    );
}
