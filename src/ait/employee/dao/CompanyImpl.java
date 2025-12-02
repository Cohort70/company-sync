package ait.employee.dao;

import ait.employee.model.Employee;
import ait.employee.model.SalesManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Predicate;

public class CompanyImpl implements Company {
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Lock rLock = rwLock.readLock();
    private final Lock wLock = rwLock.writeLock();
    private final Set<Employee> employees;
    private final int capacity;

    public CompanyImpl(int capacity) {
        this.capacity = capacity;
        employees = new HashSet<>();
    }

    // O(1)
    @Override
    public boolean addEmployee(Employee employee) {
        wLock.lock();
        try {
            if (employee == null) {
                throw new RuntimeException("null");
            }
            if (capacity == employees.size()) {
                return false;
            }
            return employees.add(employee);
        } finally {
            wLock.unlock();
        }
    }

    // O(n)
    @Override
    public Employee removeEmployee(int id) {
        wLock.lock();
        try {
            Employee victim = findEmployee(id);
            employees.remove(victim);
            return victim;
        } finally {
            wLock.unlock();
        }
    }

    // O(n)
    @Override
    public Employee findEmployee(int id) {
        rLock.lock();
        try {
            for (Employee employee : employees) {
                if (employee.getId() == id) {
                    return employee;
                }
            }
            return null;
        } finally {
            rLock.unlock();
        }
    }

    // O(1)
    @Override
    public int quantity() {
        rLock.lock();
        try {
            return employees.size();
        } finally {
            rLock.unlock();
        }
    }

    // O(n)
    @Override
    public double totalSalary() {
        rLock.lock();
        try {
            double sum = 0;
            for (Employee employee : employees) {
                sum += employee.calcSalary();
            }
            return sum;
        } finally {
            rLock.unlock();
        }
    }

    // O(n)
    @Override
    public double totalSales() {
        rLock.lock();
        try {
            double sum = 0;
            for (Employee employee : employees) {
                if (employee instanceof SalesManager sm) {
                    sum += sm.getSalesValue();
                }
            }
            return sum;
        } finally {
            rLock.unlock();
        }
    }

    // O(n)
    @Override
    public void printEmployees() {
        rLock.lock();
        try {
            System.out.println("=======================");
            for (Employee employee : employees) {
                System.out.println(employee);
            }
            System.out.println("=======================");
        } finally {
            rLock.unlock();
        }
    }

    @Override
    public Employee[] findEmployeesHoursGreaterThan(int hours) {
        Predicate<Employee> predicate = e -> e.getHours() > hours;
        return findEmployeesByPredicate(predicate);
    }

    @Override
    public Employee[] findEmployeesSalaryRange(int minSalary, int maxSalary) {
        return findEmployeesByPredicate(e -> e.calcSalary() >= minSalary && e.calcSalary() <= maxSalary);
    }

    // O(n)
    private Employee[] findEmployeesByPredicate(Predicate<Employee> predicate) {
        rLock.lock();
        try {
            List<Employee> res = new ArrayList<>();
            for (Employee employee : employees) {
                if (predicate.test(employee)) {
                    res.add(employee);
                }
            }
            return res.toArray(new Employee[0]);
        } finally {
            rLock.unlock();
        }
    }
}
