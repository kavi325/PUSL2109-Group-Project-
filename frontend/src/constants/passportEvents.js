export const PASSPORT_EVENT_TYPES = [
    'REGISTERED',
    'DONATION_LISTED',
    'DONATION_TRANSFERRED',
    'COLLECTION_REQUESTED',
    'COLLECTION_COMPLETED',
    'ASSESSED',
    'REPAIR_STARTED',
    'REPAIRED',
    'REFURBISHED',
    'PARTS_HARVESTED',
    'PART_LISTED',
    'PART_TRANSFERRED',
    'SENT_TO_RECYCLING',
    'RECYCLED',
    'CLOSED',
];

export const PART_REQUIRED_EVENT_TYPES = ['PART_LISTED', 'PART_TRANSFERRED'];

export const EVENT_META = {
    REGISTERED: { label: 'Device registered', stage: 'registration' },
    DONATION_LISTED: { label: 'Listed for donation', stage: 'donation' },
    DONATION_TRANSFERRED: { label: 'Donation transferred', stage: 'transfer' },
    COLLECTION_REQUESTED: { label: 'Collection requested', stage: 'collection' },
    COLLECTION_COMPLETED: { label: 'Collection completed', stage: 'collection' },
    ASSESSED: { label: 'Device assessed', stage: 'assessment' },
    REPAIR_STARTED: { label: 'Repair started', stage: 'repair' },
    REPAIRED: { label: 'Device repaired', stage: 'repair' },
    REFURBISHED: { label: 'Device refurbished', stage: 'repair' },
    PARTS_HARVESTED: { label: 'Parts harvested', stage: 'parts' },
    PART_LISTED: { label: 'Part listed', stage: 'parts' },
    PART_TRANSFERRED: { label: 'Part transferred', stage: 'transfer' },
    SENT_TO_RECYCLING: { label: 'Sent to recycling', stage: 'recycling' },
    RECYCLED: { label: 'Recycled', stage: 'recycling' },
    CLOSED: { label: 'Passport closed', stage: 'closed' },
};

export const DEMO_IDS = {
    devices: {
        dellLatitude5490: '10000000-0000-0000-0000-000000000001',
        samsungGalaxyA32: '10000000-0000-0000-0000-000000000002',
        hpPavilion15: '10000000-0000-0000-0000-000000000003',
        samsungGalaxyJ7: '10000000-0000-0000-0000-000000000004',
        lenovoTabM10: '10000000-0000-0000-0000-000000000005',
    },
    ramPartId: '30000000-0000-0000-0000-000000000001',
};
