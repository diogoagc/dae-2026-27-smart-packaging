package pt.ulo.estg.dei.ei.dae.academics.dtos;

import java.util.List;

public final class AccountViews {
    private AccountViews() {}

    public static final class Profile {
        public final long id;
        public final String username;
        public final String name;
        public final String email;
        public final String role;
        public final boolean active;

        public Profile(long id, String username, String name, String email, String role, boolean active) {
            this.id = id;
            this.username = username;
            this.name = name;
            this.email = email;
            this.role = role;
            this.active = active;
        }
    }

    public static final class Login {
        public final String token;
        public final String username;
        public final String name;
        public final String email;
        public final String role;

        public Login(String token, String username, String name, String email, String role) {
            this.token = token;
            this.username = username;
            this.name = name;
            this.email = email;
            this.role = role;
        }
    }

    public static final class Edited {
        public final long id;
        public final String username;
        public final String name;
        public final String email;
        public final String role;

        public Edited(long id, String username, String name, String email, String role) {
            this.id = id;
            this.username = username;
            this.name = name;
            this.email = email;
            this.role = role;
        }
    }

    public static final class Role {
        public final long id;
        public final String username;
        public final String role;

        public Role(long id, String username, String role) {
            this.id = id;
            this.username = username;
            this.role = role;
        }
    }

    public static final class Status {
        public final long id;
        public final String username;
        public final boolean active;

        public Status(long id, String username, boolean active) {
            this.id = id;
            this.username = username;
            this.active = active;
        }
    }

    public static final class Message {
        public final String message;

        public Message(String message) {
            this.message = message;
        }
    }
}
