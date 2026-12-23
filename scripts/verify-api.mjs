import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { runInNewContext } from 'node:vm';

const collection = JSON.parse(await readFile(
    new URL('../Volunteer Shift Hub.postman_collection.json', import.meta.url), 'utf8'));
const variables = Object.fromEntries(collection.variable.map(({ key, value }) => [key, value]));
variables.baseUrl = process.env.API_URL || variables.baseUrl;
const substitute = value => value.replace(/\{\{(\w+)\}\}/g, (_, key) => variables[key]);

async function request(path, expected, method = 'GET', body, headers = {}) {
    const response = await fetch(path, {
        method,
        headers,
        body
    });
    const payload = await response.json();
    assert.equal(response.status, expected, `${method} ${path}: ${JSON.stringify(payload)}`);
    return payload;
}

function verifyCollectionAssertions(item, payload, status) {
    // Provide the small subset of the Postman API used in this checked-in collection.
    const pm = {
        test: (_name, callback) => callback(),
        response: {
            code: status,
            json: () => payload,
            to: { have: { status: expected => assert.equal(status, expected) } }
        },
        collectionVariables: {
            get: key => variables[key],
            set: (key, value) => { variables[key] = value; }
        },
        expect: actual => ({
            to: {
                eql: expected => assert.deepEqual(structuredClone(actual), structuredClone(expected)),
                have: { property: key => assert.ok(Object.hasOwn(actual, key), `Missing error for ${key}: ${JSON.stringify(actual)}`) }
            }
        })
    };
    runInNewContext(item.event[0].script.exec.join('\n'), { pm });
}

if (process.argv[2] === '--after-restart') {
    const [profileId, shiftId] = process.argv.slice(3);
    assert.ok(profileId && shiftId, 'Supply the IDs printed by the initial run');
    const profile = await request(`${variables.baseUrl}/api/profiles/${profileId}`, 200);
    const shift = await request(`${variables.baseUrl}/api/listings/${shiftId}`, 200);
    assert.equal(profile.mission, 'Coordinates weekly cleanups');
    assert.equal(shift.title, 'Riverside sorting and recycling');
    assert.equal(shift.ownerId, profile.id);
    assert.deepEqual(profile.causes, []);
    assert.deepEqual(shift.causeTags, []);
    console.log('PASS: both updated records survived restart');
} else {
    const records = {};
    for (const item of collection.item) {
        const [resource, operation] = item.name.split(' · ');
        const { url, method, body, header = [] } = item.request;
        const expected = Number(item.event[0].script.exec[0].match(/HTTP (\d+)/)[1]);
        const headers = Object.fromEntries(header.map(({ key, value }) => [key, value]));
        const path = substitute(url);
        const payload = await request(path, expected, method, body && substitute(body.raw), headers);
        verifyCollectionAssertions(item, payload, expected);
        if (expected >= 400) {
            assert.deepEqual(Object.keys(payload).sort(), ['errors', 'message', 'path', 'status']);
            assert.equal(payload.status, expected);
            assert.equal(payload.path, new URL(path).pathname);
        }
        if (operation === 'Create') {
            assert.equal(typeof payload.id, 'number');
            records[resource] = payload;
        }
        if (operation === 'Retrieve' || operation === 'Unchanged after failures' || operation === 'Empty PATCH') {
            assert.deepEqual(payload, records[resource]);
        }
        if (operation === 'Replace') {
            assert.deepEqual(payload, { id: records[resource].id, ...JSON.parse(substitute(body.raw)) });
            records[resource] = payload;
        }
        if (operation === 'Patch') {
            const changes = JSON.parse(body.raw);
            assert.deepEqual(payload, { ...records[resource], ...changes });
            records[resource] = payload;
        }
        console.log(`PASS: ${item.name}`);
    }
    console.log(`After restarting, run: node scripts/verify-api.mjs --after-restart ${variables.profileId} ${variables.shiftId}`);
}
