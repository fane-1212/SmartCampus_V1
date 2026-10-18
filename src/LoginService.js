class LoginService {
    authenticate(username, password) {
        return Boolean(username && password);
    }
}

module.exports = LoginService;