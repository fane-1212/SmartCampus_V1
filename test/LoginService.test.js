const test = require('node:test');
const assert = require('node:assert/strict');
const LoginService = require('../src/LoginService');

test('accepte des identifiants non vides', () => {
    const service = new LoginService();

    assert.equal(service.authenticate('fane', 'secret123'), true);
});

test('refuse un nom d’utilisateur vide', () => {
    const service = new LoginService();

    assert.equal(service.authenticate('', 'secret123'), false);
});

test('refuse un mot de passe vide', () => {
    const service = new LoginService();

    assert.equal(service.authenticate('fane', ''), false);
});

test('refuse les champs composés uniquement d’espaces', () => {
    const service = new LoginService();

    assert.equal(service.authenticate('   ', 'secret123'), false);
    assert.equal(service.authenticate('fane', '   '), false);
});

test('refuse les valeurs de types incorrects', () => {
    const service = new LoginService();

    assert.equal(service.authenticate(123, 'secret123'), false);
    assert.equal(service.authenticate('fane', 123), false);
    assert.equal(service.authenticate(null, 'secret123'), false);
    assert.equal(service.authenticate('fane', undefined), false);
});