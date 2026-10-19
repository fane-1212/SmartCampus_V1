class LoginService {
    authenticate(username, password) {
        if (typeof username !== 'string' || typeof password !== 'string') {
            return false;
        }

        if (username.trim().length === 0 || password.trim().length === 0) {
            return false;
        }

        return true;
    }
}

module.exports = LoginService;