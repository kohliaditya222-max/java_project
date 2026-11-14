class employee{
    int empId;
    String name;
    String department;

    employee(int empId, String name, String department){
        this.name = name;
        this.empId = empId;
        this.department = department;
    }

    void display(){
        System.out.println("Name : "+name);
        System.out.println("Employee Id : " + empId);
        System.out.println("Department : "+ department);
    }
    double calSalary(){
        return 0.0;
    }
}
class FullTimeEmployee extends employee{
    double baseSalary;
    double bonus;

    FullTimeEmployee(int empId, String name, String department, double baseSalary, double bonus){
        super(empId, name, department);
        this.baseSalary = baseSalary;
        this.bonus = bonus;
    }
    @Override
    double calSalary(){
        return baseSalary + bonus;
    }

    @Override
    void display(){
        super.display();
        System.out.println("Base Salary : "+ baseSalary);
        System.out.println("Bonus : "+ bonus);
        System.out.println("Total Salary : "+ calSalary());
    }
}

class PartTimeEmployee extends employee{
    int hoursWorked;
    double hourlyRate;

    PartTimeEmployee(int empId, String name, String department, int hoursWorked, double hourlyRate){
        super(empId, name, department);
        this.hoursWorked = hoursWorked;
        this.hourlyRate =hourlyRate;
    }
    @Override
    double calSalary(){
        return hoursWorked * hourlyRate;
    }
    @Override
    void display(){
        super.display();
        System.out.println("Hors Worked : "+ hoursWorked);
        System.out.println("Hourly Rate : "+ hourlyRate);
        System.out.println("Total Salary : "+ calSalary());
    }
}
public class Main4 {
    public static void main(String[] args) {
        FullTimeEmployee emp1 = new FullTimeEmployee(101, "Rahul", "IT", 50000, 5000);
        PartTimeEmployee emp2 = new PartTimeEmployee(102, "Priya", "HR", 80, 300);

        System.out.println("--- Full-Time Employee ---");
        emp1.display();

        System.out.println("\n--- Part-Time Employee ---");
        emp2.display();
    }
}
