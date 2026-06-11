package prueba3p2;

import java.io.IOException;
import java.util.Scanner;

public class Empresa {

    public static void main(String[] args) throws IOException {
        Scanner lea = new Scanner(System.in);
        EmpleadoManager mg = new EmpleadoManager();
        int opcion = 0;

        do {
            System.out.println("\n\nMENU\n");
            System.out.println("1- Agregar Empleado");
            System.out.println("2- Listar Empleados No Despedidos");
            System.out.println("3- Agregar Venta a Empleado");
            System.out.println("4- Pagar Empleado");
            System.out.println("5- Despedir Empleado");
            System.out.println("6- Salir");
            System.out.print("Escoja una opcion: ");
            opcion = lea.nextInt();

            switch (opcion) {
                case 1:
                    System.out.print("Nombre: ");
                    String nombre = lea.next();
                    System.out.print("Salario: ");
                    double salario = lea.nextDouble();
                    mg.addEmployee(nombre, salario);
                    break;
                case 2:
                    mg.employeeList();
                    break;
                case 3:
                    System.out.print("Codigo: ");
                    int cod = lea.nextInt();
                    System.out.print("Monto: ");
                    double monto = lea.nextDouble();
                    mg.addSaleToEmployee(cod, monto);
                    break;
                case 4:
                    System.out.print("Codigo: ");
                    cod = lea.nextInt();
                    mg.payEmployee(cod);
                    break;
                case 5:
                    System.out.print("Codigo: ");
                    cod = lea.nextInt();
                    mg.fireEmployee(cod);
                    break;
                case 6:
                    System.out.println("Saliendo...");
                    break;
                default:
                    System.out.println("Opcion invalida");
            }
        } while (opcion != 6);
    }
}
