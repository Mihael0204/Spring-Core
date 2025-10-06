package school.sorokin.spring;

import java.util.ArrayList;
import java.util.List;

public class User {
    private Long id;
    private String login;
    private List<Account> accountList = new ArrayList<>();

    public User(Long id, String login) {
        this.id = id;
        this.login = login;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public List<Account> getAccountList() { return accountList; }
    public void setAccountList(List<Account> accountList) { this.accountList = accountList; }

    @Override
    public String toString() {
        return "User{id=" + id + ", login='" + login + "', accountList=" + accountList + "}";
    }
}
