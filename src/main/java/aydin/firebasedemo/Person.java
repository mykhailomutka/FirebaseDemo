package aydin.firebasedemo;


public class Person {
    private String name;
    private int age;
    private String phoneNumber;  // NEW

    public Person(String name, int age) {
        this(name, age, null);
    }

    public Person(String name, int age, String phoneNumber) {  // NEW
        this.name = name;
        this.age = age;
        this.phoneNumber = phoneNumber;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getPhoneNumber() { return phoneNumber; }     // NEW
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; } // NEW
}
