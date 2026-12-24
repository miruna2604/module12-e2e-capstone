package context;

import framework.api.ApiClients;
import framework.testdata.AccountFactory;

/** The API session of the running scenario. It starts on first use and is closed by the scenario hooks. */
public class ApiContext {

    private ApiClients clients;
    private ApiClients anonymousClients;
    private ApiClients logoutClients;
    private AccountFactory accounts;

    public ApiClients clients() {
        if (clients == null) {
            clients = new ApiClients();
        }
        return clients;
    }

    /** Prepares test users and payments through the same API session as the scenario. */
    public AccountFactory accounts() {
        if (accounts == null) {
            accounts = new AccountFactory(clients());
        }
        return accounts;
    }

    /** A separate API session that never sends the configured session cookie. */
    public ApiClients anonymousClients() {
        if (anonymousClients == null) {
            anonymousClients = new ApiClients(false);
        }
        return anonymousClients;
    }

    /** A cookie-free API session that preserves redirect responses for logout verification. */
    public ApiClients logoutClients() {
        if (logoutClients == null) {
            logoutClients = new ApiClients(false, 0);
        }
        return logoutClients;
    }

    public void close() {
        try {
            if (clients != null) {
                clients.close();
                clients = null;
                accounts = null;
            }
        } finally {
            try {
                if (anonymousClients != null) {
                    anonymousClients.close();
                    anonymousClients = null;
                }
            } finally {
                if (logoutClients != null) {
                    logoutClients.close();
                    logoutClients = null;
                }
            }
        }
    }
}
