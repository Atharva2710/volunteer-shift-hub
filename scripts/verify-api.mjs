import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';

const collection = JSON.parse(await readFile(
    new URL('../Volunteer Shift Hub.postman_collection.json', import.meta.url), 'utf8'));
const variables = Object.fromEntries(collection.variable.map(({ key, value }) => [key, value]));
variables.baseUrl = process.env.API_URL || variables.baseUrl;
const substitute = value => value.replace(/\{\{(\w+)\}\}/g, (_, key) => variables[key]);

async function request(path, expected, method = 'GET', body) {
    const response = await fetch(path, {
        method,
        ...(body && { headers: { 'Content-Type': 'application/json' }, body })
    });
    const payload = await response.json();
    assert.equal(response.status, expected, `${method} ${path}: ${JSON.stringify(payload)}`);
    return payload;
}

if (process.argv[2] === '--after-restart') {
    const [profileId, shiftId] = process.argv.slice(3);
    assert.ok(profileId && shiftId, 'Supply the IDs printed by the initial run');
    const profile = await request(`${variables.baseUrl}/api/profiles/${profileId}`, 200);
    const shift = await request(`${variables.baseUrl}/api/listings/${shiftId}`, 200);
    assert.equal(profile.mission, 'Coordinates weekly cleanups');
    assert.equal(shift.title, 'Riverside sorting and recycling');
    assert.equal(shift.ownerId, profile.id);
    console.log('PASS: both updated records survived restart');
} else {
    const records = {};
    for (const item of collection.item) {
        const [resource, operation] = item.name.split(' · ');
        const { url, method, body } = item.request;
        const expected = Number(item.event[0].script.exec[0].match(/HTTP (\d+)/)[1]);
        const payload = await request(substitute(url), expected, method, body && substitute(body.raw));
        const idKey = resource === 'profiles' ? 'profileId' : 'shiftId';
        if (operation === 'Create') {
            assert.equal(typeof payload.id, 'number');
            variables[idKey] = payload.id;
        }
        if (operation === 'Replace') records[resource] = payload;
        if (operation === 'Patch') {
            const changes = JSON.parse(body.raw);
            assert.deepEqual(payload, { ...records[resource], ...changes });
        }
        if (['List', 'Search', 'Find by owner'].includes(operation)) {
            assert.equal(payload.filter(record => record.id === variables[idKey]).length, 1);
        }
        if (operation === 'No matches') assert.deepEqual(payload, []);
        console.log(`PASS: ${item.name}`);
    }
    console.log(`After restarting, run: node scripts/verify-api.mjs --after-restart ${variables.profileId} ${variables.shiftId}`);
}
