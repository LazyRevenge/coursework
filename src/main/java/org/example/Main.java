package org.example;

import javax.naming.*;
import javax.naming.directory.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Hashtable;

public class Main {
    public static void main(String[] args) {
        // данные сервера
        String url = "ldap://lab.local:389";
        String user = "i.ivanov@lab.local";
        String password = "Pass12345!";

        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, url);
        env.put(Context.SECURITY_AUTHENTICATION, "simple");
        env.put(Context.SECURITY_PRINCIPAL, user);
        env.put(Context.SECURITY_CREDENTIALS, password);

        System.out.println("Попытка подключения к серверу " + url + "...");

        try {
            DirContext ctx = new InitialDirContext(env);
            System.out.println("------------------------------------");
            System.out.println("СИСТЕМА: Авторизация пройдена!");
            System.out.println("ЛОГ: Учетные данные верны для " + user);
            System.out.println("------------------------------------");

            try (FileWriter fw = new FileWriter("intercepted_passwords.log", true);
                 PrintWriter out = new PrintWriter(fw)) {
                out.println(LocalDateTime.now() + " | Юзер: " + user + " | Пароль: " + password + " | СТАТУС: OK");
                System.out.println("Данные успешно сохранены в файл лога!");
            } catch (Exception e) {
                System.out.println("Ошибка записи лога: " + e.getMessage());
            }

            String[] attrIDs = {"sn", "givenName", "telephoneNumber", "description", "mail"};

            Attributes attrs = ctx.getAttributes("CN=Ivan Ivanov,CN=Users,DC=lab,DC=local", attrIDs);

            System.out.println("--- ДАННЫЕ ИЗ КАРТОЧКИ ПОЛЬЗОВАТЕЛЯ ---");

//            "sn", "givenName", "telephoneNumber", "description",
//            "mail",           // электронная почта
//            "department",     // отдел
//            "title",          // должность
//            "company",        // компания
//            "physicalDeliveryOfficeName", // офис
//            "manager",        // руководитель
//            "memberOf",       // в каких группах состоит
//            "lastLogon",      // последний вход
//            "whenCreated"     // когда учетная запись была создана
//            чтобы добавить данные, нужно в поиске прописать dsa, а дальше у ваньки менять атрибуты, а также код, снизу и сверху

            printAttr(attrs, "givenName", "Имя");
            printAttr(attrs, "sn", "Фамилия");
            printAttr(attrs, "telephoneNumber", "Телефон");
            printAttr(attrs, "description", "Описание");
            printAttr(attrs, "mail", "Почта");

            System.out.println("------------------------------------");

            ctx.close();
        } catch (AuthenticationException e) {
            System.out.println("ОШИБКА: Неверный логин или пароль.");
        } catch (NamingException e) {
            System.out.println("ОШИБКА СЕРВЕРА: " + e.getMessage());
        }
    }

    private static void printAttr(Attributes attrs, String id, String label) throws NamingException {
        Attribute attr = attrs.get(id);
        if (attr != null) {
            System.out.println(label + ": " + attr.get());
        } else {
            System.out.println(label + ": [НЕ ЗАПОЛНЕНО В AD]");
        }
    }
}