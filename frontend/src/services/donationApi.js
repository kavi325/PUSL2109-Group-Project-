import axios from 'axios';

const donationApi = axios.create({
    baseURL: import.meta.env.VITE_DONATION_API_URL
        || 'http://localhost:8082/api/donations',
    headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
    },
});

export async function getDonations(params) {
    const response = await donationApi.get('', { params });
    return response.data;
}

export async function getDonationById(id) {
    const response = await donationApi.get(`/${encodeURIComponent(id)}`);
    return response.data;
}

export async function createDonation(data) {
    const response = await donationApi.post('', data);
    return response.data;
}

export async function createRequest(listingId, data) {
    const response = await donationApi.post(
        `/${encodeURIComponent(listingId)}/requests`,
        data,
    );
    return response.data;
}

export async function approveRequest(listingId, requestId, actorId) {
    const response = await donationApi.post(
        `/${encodeURIComponent(listingId)}/requests/${encodeURIComponent(requestId)}/approve`,
        { actorId },
    );
    return response.data;
}

export async function rejectRequest(listingId, requestId, actorId) {
    const response = await donationApi.post(
        `/${encodeURIComponent(listingId)}/requests/${encodeURIComponent(requestId)}/reject`,
        { actorId },
    );
    return response.data;
}

export async function confirmHandover(listingId, actorId) {
    const response = await donationApi.post(
        `/${encodeURIComponent(listingId)}/handover`,
        { actorId },
    );
    return response.data;
}

export async function cancelListing(listingId, actorId) {
    const response = await donationApi.post(
        `/${encodeURIComponent(listingId)}/cancel`,
        { actorId },
    );
    return response.data;
}

export function extractDonationApiError(error) {
    const response = error?.response;
    const message = response?.data?.message;

    if (!response) {
        return {
            status: null,
            message: 'Donation service is unreachable. Check that it is running on port 8082.',
        };
    }

    return {
        status: Number.isInteger(response.data?.status)
            ? response.data.status
            : response.status ?? null,
        message: typeof message === 'string' && message.trim()
            ? message
            : 'The donation request failed. Please try again.',
    };
}
