import { useCallback, useEffect, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import AppendEventForm from '../components/passport/AppendEventForm';
import PartHistoryPanel from '../components/passport/PartHistoryPanel';
import PassportTimeline from '../components/passport/PassportTimeline';
import { DEMO_IDS, EVENT_META } from '../constants/passportEvents.js';
import {
    createPassport,
    extractApiError,
    getTimelineByDeviceId,
    listPassports,
} from '../services/passportApi.js';
import '../styles/passport.css';

const UUID_PATTERN = '[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}';

function displayError(error) {
    const { status, message } = error;
    return status ? `Request failed (${status}): ${message}` : message;
}

function formatDemoLabel(key) {
    return key.replace(/([a-z])([A-Z])/g, '$1 $2').replace(/^./, (letter) => letter.toUpperCase());
}

function stageClass(eventType) {
    return `pp-stage-${EVENT_META[eventType]?.stage || 'other'}`;
}

function stageLabel(eventType) {
    return EVENT_META[eventType]?.label || (eventType ? eventType.replace(/_/g, ' ') : 'No events yet');
}

export default function PassportPage() {
    const { deviceId } = useParams();
    const navigate = useNavigate();
    const [passports, setPassports] = useState([]);
    const [passportsLoading, setPassportsLoading] = useState(true);
    const [passportsError, setPassportsError] = useState('');
    const [timeline, setTimeline] = useState(null);
    const [timelineLoading, setTimelineLoading] = useState(false);
    const [timelineError, setTimelineError] = useState('');
    const [selectedEventType, setSelectedEventType] = useState('');
    const [selectedPartId, setSelectedPartId] = useState('');
    const [activeView, setActiveView] = useState('timeline');
    const [deviceSearch, setDeviceSearch] = useState('');
    const [createDeviceId, setCreateDeviceId] = useState('');
    const [createActorId, setCreateActorId] = useState('');
    const [createSource, setCreateSource] = useState('passport-ui');
    const [createDescription, setCreateDescription] = useState('');
    const [createLoading, setCreateLoading] = useState(false);
    const [createError, setCreateError] = useState('');
    const [createSuccess, setCreateSuccess] = useState('');
    const [listRefresh, setListRefresh] = useState(0);
    const [timelineRefresh, setTimelineRefresh] = useState(0);
    const listRequest = useRef(0);
    const timelineRequest = useRef(0);
    const createFormRef = useRef(null);
    const partHistoryRef = useRef(null);

    const refreshPassports = useCallback(async () => {
        const requestId = ++listRequest.current;
        setPassportsLoading(true);
        setPassportsError('');
        try {
            const result = await listPassports();
            if (requestId === listRequest.current) {
                setPassports(Array.isArray(result) ? result : []);
            }
        } catch (error) {
            if (requestId === listRequest.current) {
                setPassportsError(displayError(extractApiError(error)));
            }
        } finally {
            if (requestId === listRequest.current) setPassportsLoading(false);
        }
    }, []);

    const refreshTimeline = useCallback(async (targetDeviceId, eventType = '') => {
        if (!targetDeviceId) {
            setTimeline(null);
            setTimelineError('');
            setTimelineLoading(false);
            return;
        }

        const requestId = ++timelineRequest.current;
        setTimelineLoading(true);
        setTimelineError('');
        try {
            const result = await getTimelineByDeviceId(targetDeviceId, eventType);
            if (requestId === timelineRequest.current) setTimeline(result);
        } catch (error) {
            if (requestId === timelineRequest.current) {
                setTimeline(null);
                setTimelineError(displayError(extractApiError(error)));
            }
        } finally {
            if (requestId === timelineRequest.current) setTimelineLoading(false);
        }
    }, []);

    useEffect(() => {
        refreshPassports();
    }, [listRefresh, refreshPassports]);

    useEffect(() => {
        setDeviceSearch(deviceId || '');
        setSelectedEventType('');
        setSelectedPartId('');
        setActiveView('timeline');
        if (deviceId) {
            refreshTimeline(deviceId, '');
        } else {
            timelineRequest.current += 1;
            setTimeline(null);
            setTimelineError('');
            setTimelineLoading(false);
        }
    }, [deviceId, refreshTimeline]);

    useEffect(() => {
        if (activeView === 'part-history' && selectedPartId) {
            partHistoryRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
    }, [activeView, selectedPartId]);

    function openDevice(targetDeviceId) {
        const value = targetDeviceId.trim();
        if (value) navigate(`/passports/device/${encodeURIComponent(value)}`);
    }

    function handleDeviceSearch(event) {
        event.preventDefault();
        openDevice(deviceSearch);
    }

    function handleFilterChange(eventType) {
        setSelectedEventType(eventType);
        if (deviceId) refreshTimeline(deviceId, eventType);
    }

    async function handleCreatePassport(event) {
        event.preventDefault();
        setCreateError('');
        setCreateSuccess('');
        setCreateLoading(true);

        const payload = {
            deviceId: createDeviceId.trim(),
            actorId: createActorId.trim() || null,
            source: createSource.trim() || null,
            description: createDescription.trim() || null,
        };

        try {
            const createdPassport = await createPassport(payload);
            setCreateDeviceId('');
            setCreateActorId('');
            setCreateSource('passport-ui');
            setCreateDescription('');
            setCreateSuccess('Passport created. Opening its timeline…');
            if (createFormRef.current) createFormRef.current.open = false;
            setListRefresh((value) => value + 1);
            openDevice(createdPassport?.deviceId || payload.deviceId);
        } catch (error) {
            setCreateError(displayError(extractApiError(error)));
        } finally {
            setCreateLoading(false);
        }
    }

    function handleEventAppended() {
        refreshTimeline(deviceId, selectedEventType);
        setListRefresh((value) => value + 1);
    }

    function handleSelectPart(partId) {
        setSelectedPartId(partId);
        setActiveView('part-history');
    }

    return (
        <main
            className="passport-page"
            style={{ minHeight: '100vh', padding: 24, background: '#0f172a' }}
        >
            <div style={{ width: '100%', maxWidth: 1180, margin: '0 auto', display: 'grid', gap: 20 }}>
                <section className="passport-page pp-panel" aria-labelledby="pp-directory-title">
                    <header className="pp-header">
                        <div>
                            <p className="pp-eyebrow">E-waste management</p>
                            <h1 className="pp-title" id="pp-directory-title">Digital Product Passports</h1>
                            <p className="pp-panel-subtitle">Browse device passports or look one up by its UUID.</p>
                        </div>
                    </header>

                    <form className="pp-history-form" onSubmit={handleDeviceSearch}>
                        <label className="pp-field">
                            <span className="pp-field-label">Device UUID</span>
                            <input
                                className="pp-input"
                                type="text"
                                value={deviceSearch}
                                onChange={(event) => setDeviceSearch(event.target.value)}
                                placeholder="xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
                                pattern={UUID_PATTERN}
                                title="Enter a valid device UUID."
                                required
                            />
                        </label>
                        <button className="pp-button" type="submit">Find passport</button>
                    </form>

                    <div className="pp-history-actions" aria-label="Demo devices">
                        {Object.entries(DEMO_IDS.devices).map(([key, demoDeviceId]) => (
                            <button
                                className="pp-button pp-button-secondary"
                                type="button"
                                key={demoDeviceId}
                                onClick={() => {
                                    setDeviceSearch(demoDeviceId);
                                    openDevice(demoDeviceId);
                                }}
                            >
                                {formatDemoLabel(key)}
                            </button>
                        ))}
                    </div>

                    <details className="pp-create-details" ref={createFormRef} style={{ marginTop: 20 }}>
                        <summary style={{ color: '#7dd3fc', cursor: 'pointer', fontWeight: 750 }}>
                            Create New Passport
                        </summary>
                        {createError && <div className="pp-alert pp-alert-error" role="alert">{createError}</div>}
                        {createSuccess && <div className="pp-alert pp-alert-success" role="status">{createSuccess}</div>}
                        <form onSubmit={handleCreatePassport} style={{ marginTop: 16 }}>
                            <div className="pp-form-grid">
                                <label className="pp-field">
                                    <span className="pp-field-label">Device UUID <span className="pp-required">(required)</span></span>
                                    <input
                                        className="pp-input"
                                        type="text"
                                        value={createDeviceId}
                                        onChange={(event) => setCreateDeviceId(event.target.value)}
                                        placeholder="xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
                                        pattern={UUID_PATTERN}
                                        title="Enter a valid device UUID."
                                        required
                                        disabled={createLoading}
                                    />
                                </label>
                                <label className="pp-field">
                                    <span className="pp-field-label">Actor ID (optional)</span>
                                    <input
                                        className="pp-input"
                                        type="text"
                                        value={createActorId}
                                        onChange={(event) => setCreateActorId(event.target.value)}
                                        placeholder="Actor UUID"
                                        pattern={UUID_PATTERN}
                                        title="Enter a valid UUID."
                                        disabled={createLoading}
                                    />
                                </label>
                                <label className="pp-field">
                                    <span className="pp-field-label">Source (optional)</span>
                                    <input
                                        className="pp-input"
                                        type="text"
                                        value={createSource}
                                        onChange={(event) => setCreateSource(event.target.value)}
                                        maxLength={30}
                                        placeholder="passport-ui"
                                        disabled={createLoading}
                                    />
                                </label>
                                <label className="pp-field pp-field-full">
                                    <span className="pp-field-heading">
                                        <span className="pp-field-label">Description</span>
                                        <span className="pp-character-count">{createDescription.length}/500</span>
                                    </span>
                                    <textarea
                                        className="pp-textarea"
                                        value={createDescription}
                                        onChange={(event) => setCreateDescription(event.target.value)}
                                        maxLength={500}
                                        rows={3}
                                        placeholder="Optional passport creation note"
                                        disabled={createLoading}
                                    />
                                </label>
                            </div>
                            <button className="pp-button" type="submit" disabled={createLoading}>
                                {createLoading ? 'Creating…' : 'Create passport'}
                            </button>
                        </form>
                    </details>

                    <div className="pp-section-heading">
                        <div>
                            <h2 className="pp-panel-title">Passport directory</h2>
                            <p className="pp-panel-subtitle">
                                {passportsLoading ? 'Loading passports…' : `${passports.length} passport${passports.length === 1 ? '' : 's'} found`}
                            </p>
                        </div>
                        <button
                            className="pp-button pp-button-secondary"
                            type="button"
                            onClick={() => setListRefresh((value) => value + 1)}
                            disabled={passportsLoading}
                        >
                            Refresh list
                        </button>
                    </div>

                    {passportsError && <div className="pp-alert pp-alert-error" role="alert">{passportsError}</div>}
                    {!passportsLoading && !passportsError && passports.length === 0 && (
                        <div className="pp-empty-state">No passports found. Look up a device or create a new passport.</div>
                    )}
                    {passports.length > 0 && (
                        <div
                            className="pp-summary-grid"
                            aria-label="Passport list"
                            style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(min(100%, 245px), 1fr))' }}
                        >
                            {passports.map((passport) => {
                                const latestEventType = passport.latestEventType;
                                const selected = passport.deviceId === deviceId;
                                return (
                                    <button
                                        className="pp-summary-card"
                                        type="button"
                                        key={passport.passportId}
                                        onClick={() => openDevice(passport.deviceId)}
                                        aria-current={selected ? 'page' : undefined}
                                        style={{
                                            width: '100%',
                                            borderColor: selected ? '#38bdf8' : undefined,
                                            color: 'inherit',
                                            cursor: 'pointer',
                                            font: 'inherit',
                                            textAlign: 'left',
                                        }}
                                    >
                                        <span className="pp-summary-label">Device ID</span>
                                        <span className="pp-summary-value">{passport.deviceId}</span>
                                        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 8, marginTop: 12 }}>
                                            <span className={`pp-stage-badge ${stageClass(latestEventType)}`}>
                                                {stageLabel(latestEventType)}
                                            </span>
                                            <span className={`pp-status ${passport.closed ? 'pp-status-closed' : 'pp-status-active'}`}>
                                                {passport.closed ? 'CLOSED' : 'ACTIVE'}
                                            </span>
                                        </div>
                                        <span className="pp-summary-label" style={{ margin: '12px 0 0' }}>
                                            {passport.eventCount ?? passport.totalEvents ?? 0} events
                                        </span>
                                    </button>
                                );
                            })}
                        </div>
                    )}
                    {passportsLoading && passports.length === 0 && (
                        <div className="pp-empty-state" role="status">Loading passport directory…</div>
                    )}
                </section>

                {deviceId ? (
                    <section className="passport-page" aria-label="Selected passport">
                        <nav
                            aria-label="Passport views"
                            style={{ display: 'flex', flexWrap: 'wrap', gap: 10, marginBottom: 14 }}
                        >
                            <button
                                className={`pp-button ${activeView === 'timeline' ? '' : 'pp-button-secondary'}`}
                                type="button"
                                aria-pressed={activeView === 'timeline'}
                                onClick={() => setActiveView('timeline')}
                            >
                                Device Timeline
                            </button>
                            <button
                                className={`pp-button ${activeView === 'part-history' ? '' : 'pp-button-secondary'}`}
                                type="button"
                                aria-pressed={activeView === 'part-history'}
                                onClick={() => setActiveView('part-history')}
                            >
                                Part History
                            </button>
                        </nav>

                        {activeView === 'timeline' ? (
                            <div style={{ display: 'grid', gap: 18 }}>
                                {timelineError && <div className="pp-alert pp-alert-error" role="alert">{timelineError}</div>}
                                <PassportTimeline
                                    timeline={timeline}
                                    selectedEventType={selectedEventType}
                                    onFilterChange={handleFilterChange}
                                    onSelectPart={handleSelectPart}
                                    loading={timelineLoading}
                                />
                                {timeline && (
                                    <AppendEventForm
                                        deviceId={deviceId}
                                        isClosed={timeline.closed}
                                        onEventAppended={handleEventAppended}
                                    />
                                )}
                            </div>
                        ) : (
                            <div ref={partHistoryRef}>
                                <PartHistoryPanel initialPartId={selectedPartId} />
                            </div>
                        )}
                    </section>
                ) : (
                    <section className="passport-page pp-panel" aria-label="Select a passport">
                        <div className="pp-empty-state">
                            Choose a passport from the directory, use a demo device, or search by Device UUID to view its timeline.
                        </div>
                    </section>
                )}
            </div>
        </main>
    );
}
