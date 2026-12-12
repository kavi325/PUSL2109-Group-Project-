import { useCallback, useEffect, useState } from 'react';
import {
    approveRequest,
    cancelListing,
    confirmHandover,
    createDonation,
    createRequest,
    extractDonationApiError,
    getDonationById,
    getDonations,
    rejectRequest,
} from '../services/donationApi.js';
import '../styles/donations.css';

const LISTING_IDS_KEY = 'circularloop.donations.listingIds';
const REQUEST_IDS_KEY = 'circularloop.donations.requestIds';
const STATUS_CLASS = {
    OPEN: 'open',
    REQUESTED: 'requested',
    APPROVED: 'approved',
    HANDED_OVER: 'handed-over',
    CANCELLED: 'cancelled',
};

function readStoredArray(key) {
    try {
        const value = JSON.parse(window.localStorage.getItem(key) || '[]');
        return Array.isArray(value) ? value.filter((item) => typeof item === 'string') : [];
    } catch {
        return [];
    }
}

function saveStoredArray(key, values) {
    window.localStorage.setItem(key, JSON.stringify([...new Set(values)]));
}

function getErrorMessage(error) {
    const { status, message } = extractDonationApiError(error);
    return status ? `Request failed (${status}): ${message}` : message;
}

function makeUuid() {
    return window.crypto.randomUUID();
}

export default function DonationsPage() {
    const [listings, setListings] = useState([]);
    const [loading, setLoading] = useState(true);
    const [working, setWorking] = useState(false);
    const [error, setError] = useState('');
    const [notice, setNotice] = useState('');
    const [actorId, setActorId] = useState('');
    const [pickupAreaFilter, setPickupAreaFilter] = useState('');
    const [appliedPickupArea, setAppliedPickupArea] = useState('');
    const [requestIds, setRequestIds] = useState(() => {
        try {
            return JSON.parse(window.localStorage.getItem(REQUEST_IDS_KEY) || '{}') || {};
        } catch {
            return {};
        }
    });
    const [requestMessages, setRequestMessages] = useState({});
    const [createForm, setCreateForm] = useState({
        deviceId: '',
        donorId: '',
        description: '',
        pickupArea: '',
    });

    const refreshDonations = useCallback(async (area = appliedPickupArea) => {
        setLoading(true);
        setError('');
        try {
            const openListings = await getDonations(area ? { pickupArea: area } : undefined);
            const ids = [...new Set([
                ...readStoredArray(LISTING_IDS_KEY),
                ...openListings.map((listing) => listing.id),
            ])];
            saveStoredArray(LISTING_IDS_KEY, ids);

            const knownResults = await Promise.allSettled(
                ids.map((id) => getDonationById(id)),
            );
            const knownListings = knownResults
                .filter((result) => result.status === 'fulfilled')
                .map((result) => result.value);
            const byId = new Map(openListings.map((listing) => [listing.id, listing]));
            knownListings.forEach((listing) => byId.set(listing.id, listing));

            const rejected = knownResults.find((result) => result.status === 'rejected');
            if (rejected) {
                throw rejected.reason;
            }

            const visible = [...byId.values()].filter((listing) => (
                !area || listing.pickupArea?.toLowerCase().includes(area.toLowerCase())
            ));
            setListings(visible.sort((left, right) => (
                new Date(right.createdAt || 0) - new Date(left.createdAt || 0)
            )));
        } catch (loadError) {
            setError(getErrorMessage(loadError));
        } finally {
            setLoading(false);
        }
    }, [appliedPickupArea]);

    useEffect(() => {
        refreshDonations();
    }, [refreshDonations]);

    function saveRequestId(listingId, requestId) {
        const next = { ...requestIds, [listingId]: requestId };
        setRequestIds(next);
        window.localStorage.setItem(REQUEST_IDS_KEY, JSON.stringify(next));
    }

    async function updateListing(listingId, action, successMessage) {
        setWorking(true);
        setError('');
        setNotice('');
        try {
            const result = await action();
            if (successMessage === 'request' && result?.listingId && result?.id) {
                saveRequestId(listingId, result.id);
                setNotice(`Request submitted. Share this request ID with the donor: ${result.id}`);
            } else if (result?.id && result?.deviceId) {
                saveStoredArray(LISTING_IDS_KEY, [
                    ...readStoredArray(LISTING_IDS_KEY),
                    result.id,
                ]);
                setNotice(successMessage || 'Donation listing created.');
            } else {
                setNotice(successMessage || 'Donation updated.');
            }
            await refreshDonations();
        } catch (actionError) {
            setError(getErrorMessage(actionError));
        } finally {
            setWorking(false);
        }
    }

    async function handleCreateListing(event) {
        event.preventDefault();
        setWorking(true);
        setError('');
        setNotice('');
        try {
            const created = await createDonation(createForm);
            saveStoredArray(LISTING_IDS_KEY, [
                ...readStoredArray(LISTING_IDS_KEY),
                created.id,
            ]);
            setCreateForm({ deviceId: '', donorId: actorId, description: '', pickupArea: '' });
            setNotice('Donation listing created.');
            await refreshDonations();
        } catch (createError) {
            setError(getErrorMessage(createError));
        } finally {
            setWorking(false);
        }
    }

    function applyPickupFilter(event) {
        event.preventDefault();
        const area = pickupAreaFilter.trim();
        setAppliedPickupArea(area);
        refreshDonations(area);
    }

    async function submitRequest(listing) {
        const requesterId = actorId.trim();
        if (!requesterId) {
            setError('Enter an active actor UUID to submit a request.');
            return;
        }
        const message = requestMessages[listing.id]?.trim();
        if (!message) {
            setError('Enter a short message with your request.');
            return;
        }
        await updateListing(listing.id, () => createRequest(listing.id, {
            requesterId,
            message,
        }), 'request');
    }

    async function decideRequest(listing, decision) {
        const id = requestIds[listing.id]?.trim();
        const actor = actorId.trim();
        if (!actor) {
            setError('Enter the donor UUID in the active actor field.');
            return;
        }
        if (!id) {
            setError('Enter the donation request ID to approve or reject.');
            return;
        }
        const action = decision === 'approve' ? approveRequest : rejectRequest;
        await updateListing(
            listing.id,
            () => action(listing.id, id, actor),
            decision === 'approve' ? 'Request approved.' : 'Request rejected.',
        );
    }

    async function actAsDonor(listing, action, successMessage) {
        const actor = actorId.trim();
        if (!actor) {
            setError('Enter the donor UUID in the active actor field.');
            return;
        }
        await updateListing(
            listing.id,
            () => action(listing.id, actor),
            successMessage,
        );
    }

    return (
        <main className="donations-page">
            <div className="donations-container">
                <header className="donations-header">
                    <div>
                        <p className="donations-eyebrow">CIRCULARLOOP • COMMUNITY</p>
                        <h1 className="donations-title">Device Donations</h1>
                        <p className="donations-muted">
                            Give working devices a second life by connecting donors and requesters.
                        </p>
                    </div>
                    <button
                        className="donations-button donations-button-secondary"
                        type="button"
                        onClick={() => refreshDonations()}
                        disabled={loading || working}
                    >
                        Refresh listings
                    </button>
                </header>

                <section className="donations-panel donations-actor-panel">
                    <div>
                        <h2 className="donations-panel-title">Active actor UUID</h2>
                        <p className="donations-muted">
                            Used as the requester or donor for actions. Enter a test UUID or generate one.
                        </p>
                    </div>
                    <div className="donations-inline-field">
                        <input
                            aria-label="Active actor UUID"
                            value={actorId}
                            onChange={(event) => {
                                const value = event.target.value;
                                setActorId(value);
                                setCreateForm((form) => ({ ...form, donorId: value }));
                            }}
                            placeholder="00000000-0000-0000-0000-000000000001"
                        />
                        <button
                            className="donations-button donations-button-secondary"
                            type="button"
                            onClick={() => {
                                const value = makeUuid();
                                setActorId(value);
                                setCreateForm((form) => ({ ...form, donorId: value }));
                            }}
                        >
                            Generate UUID
                        </button>
                    </div>
                </section>

                {error && <div className="donations-alert donations-alert-error" role="alert">{error}</div>}
                {notice && <div className="donations-alert donations-alert-success" role="status">{notice}</div>}

                <section className="donations-panel">
                    <div className="donations-section-heading">
                        <div>
                            <h2 className="donations-panel-title">Create Donation Listing</h2>
                            <p className="donations-muted">List an existing device for free pickup.</p>
                        </div>
                    </div>
                    <form className="donations-form-grid" onSubmit={handleCreateListing}>
                        <label className="donations-field">
                            <span>Device UUID</span>
                            <input
                                required
                                value={createForm.deviceId}
                                onChange={(event) => setCreateForm({ ...createForm, deviceId: event.target.value })}
                                placeholder="Device ID"
                            />
                        </label>
                        <label className="donations-field">
                            <span>Donor UUID</span>
                            <input
                                required
                                value={createForm.donorId}
                                onChange={(event) => setCreateForm({ ...createForm, donorId: event.target.value })}
                                placeholder="Donor ID"
                            />
                        </label>
                        <label className="donations-field donations-field-wide">
                            <span>Description</span>
                            <textarea
                                maxLength="1000"
                                rows="3"
                                value={createForm.description}
                                onChange={(event) => setCreateForm({ ...createForm, description: event.target.value })}
                                placeholder="Describe the device and its condition"
                            />
                        </label>
                        <label className="donations-field">
                            <span>Pickup area</span>
                            <input
                                maxLength="120"
                                value={createForm.pickupArea}
                                onChange={(event) => setCreateForm({ ...createForm, pickupArea: event.target.value })}
                                placeholder="e.g. Colombo"
                            />
                        </label>
                        <div className="donations-form-submit">
                            <button className="donations-button donations-button-primary" type="submit" disabled={working}>
                                {working ? 'Please wait…' : 'Create listing'}
                            </button>
                        </div>
                    </form>
                </section>

                <section className="donations-listings-section">
                    <div className="donations-section-heading">
                        <div>
                            <h2 className="donations-panel-title">Donation listings</h2>
                            <p className="donations-muted">
                                Open listings come from the service. This browser also remembers listings it has already seen.
                            </p>
                        </div>
                        <form className="donations-filter" onSubmit={applyPickupFilter}>
                            <input
                                aria-label="Filter by pickup area"
                                value={pickupAreaFilter}
                                onChange={(event) => setPickupAreaFilter(event.target.value)}
                                placeholder="Filter by pickup area"
                            />
                            <button className="donations-button donations-button-secondary" type="submit">
                                Filter
                            </button>
                        </form>
                    </div>

                    {loading ? (
                        <div className="donations-empty">Loading donation listings…</div>
                    ) : listings.length === 0 ? (
                        <div className="donations-empty">No donation listings found for this area.</div>
                    ) : (
                        <div className="donations-listings">
                            {listings.map((listing) => (
                                <article className="donations-card" key={listing.id}>
                                    <div className="donations-card-header">
                                        <div>
                                            <p className="donations-card-label">DEVICE</p>
                                            <h3 className="donations-device-id">{listing.deviceId}</h3>
                                        </div>
                                        <span className={`donations-status status-${STATUS_CLASS[listing.status] || 'other'}`}>
                                            {listing.status}
                                        </span>
                                    </div>
                                    {listing.description && <p className="donations-description">{listing.description}</p>}
                                    <dl className="donations-details">
                                        <div><dt>Pickup area</dt><dd>{listing.pickupArea || 'Not specified'}</dd></div>
                                        <div><dt>Donor</dt><dd>{listing.donorId}</dd></div>
                                        <div><dt>Listing ID</dt><dd>{listing.id}</dd></div>
                                    </dl>

                                    {listing.status === 'OPEN' && (
                                        <div className="donations-actions donations-request-action">
                                            <label className="donations-field donations-message-field">
                                                <span>Request message</span>
                                                <input
                                                    required
                                                    maxLength="500"
                                                    value={requestMessages[listing.id] || ''}
                                                    onChange={(event) => setRequestMessages({
                                                        ...requestMessages,
                                                        [listing.id]: event.target.value,
                                                    })}
                                                    placeholder="Add a short message"
                                                />
                                            </label>
                                            <button
                                                className="donations-button donations-button-primary"
                                                type="button"
                                                disabled={working}
                                                onClick={() => submitRequest(listing)}
                                            >
                                                Request device
                                            </button>
                                        </div>
                                    )}

                                    {(listing.status === 'REQUESTED' || listing.status === 'APPROVED') && (
                                        <div className="donations-actions donations-donor-actions">
                                            {listing.status === 'REQUESTED' && (
                                                <>
                                                    <label className="donations-field donations-message-field">
                                                        <span>Request UUID (provided to requester)</span>
                                                        <input
                                                            value={requestIds[listing.id] || ''}
                                                            onChange={(event) => saveRequestId(listing.id, event.target.value)}
                                                            placeholder="Paste request ID"
                                                        />
                                                    </label>
                                                    <button
                                                        className="donations-button donations-button-primary"
                                                        type="button"
                                                        disabled={working}
                                                        onClick={() => decideRequest(listing, 'approve')}
                                                    >
                                                        Approve
                                                    </button>
                                                    <button
                                                        className="donations-button donations-button-danger"
                                                        type="button"
                                                        disabled={working}
                                                        onClick={() => decideRequest(listing, 'reject')}
                                                    >
                                                        Reject
                                                    </button>
                                                </>
                                            )}
                                            {listing.status === 'APPROVED' && (
                                                <button
                                                    className="donations-button donations-button-primary"
                                                    type="button"
                                                    disabled={working}
                                                    onClick={() => actAsDonor(
                                                        listing,
                                                        confirmHandover,
                                                        'Handover confirmed.',
                                                    )}
                                                >
                                                    Confirm handover
                                                </button>
                                            )}
                                            <button
                                                className="donations-button donations-button-danger"
                                                type="button"
                                                disabled={working}
                                                onClick={() => actAsDonor(
                                                    listing,
                                                    cancelListing,
                                                    'Donation listing cancelled.',
                                                )}
                                            >
                                                Cancel listing
                                            </button>
                                        </div>
                                    )}

                                    {listing.status === 'OPEN' && (
                                        <div className="donations-card-footer">
                                            <button
                                                className="donations-button donations-button-danger"
                                                type="button"
                                                disabled={working}
                                                onClick={() => actAsDonor(
                                                    listing,
                                                    cancelListing,
                                                    'Donation listing cancelled.',
                                                )}
                                            >
                                                Cancel listing
                                            </button>
                                        </div>
                                    )}
                                </article>
                            ))}
                        </div>
                    )}
                </section>
            </div>
        </main>
    );
}
