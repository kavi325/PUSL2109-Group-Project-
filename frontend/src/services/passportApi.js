import axios from 'axios';

const passportApi = axios.create({
    baseURL: import.meta.env.VITE_PASSPORT_API_URL
        || 'http://localhost:8088/api/passports',
    headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json',
    },
});

export async function listPassports() {
    const response = await passportApi.get('');
    return response.data;
}

export async function createPassport(payload) {
    const response = await passportApi.post('', payload);
    return response.data;
}

export async function getPassportById(passportId) {
    const response = await passportApi.get(`/${passportId}`);
    return response.data;
}

export async function getTimelineByDeviceId(deviceId, eventType) {
    const response = await passportApi.get(`/device/${deviceId}`, {
        params: eventType ? { eventType } : undefined,
    });
    return response.data;
}

export async function appendPassportEvent(deviceId, payload) {
    const response = await passportApi.post(`/device/${deviceId}/events`, payload);
    return response.data;
}

export async function getPartHistory(partId) {
    const response = await passportApi.get(`/parts/${partId}/history`);
    return response.data;
}

export function extractApiError(error) {
    const response = error?.response;
    const data = response?.data;
    const hasBackendMessage =
        typeof data?.message === 'string' && data.message.trim().length > 0;

    if (!response) {
        return {
            status: null,
            message: 'Passport service is unreachable. Check that it is running on port 8088.',
        };
    }

    return {
        status: Number.isInteger(data?.status) ? data.status : response.status ?? null,
        message: hasBackendMessage
            ? data.message
            : 'The passport request failed. Please try again.',
    };
}
