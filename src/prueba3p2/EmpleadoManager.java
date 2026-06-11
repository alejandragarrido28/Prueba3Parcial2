package prueba3p2;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class EmpleadoManager {

    private RandomAccessFile rcods, remps;

    /*
        Formato
     1- Codigo.emp
       int code;
     
     2- Empleado.emp
      int code;
      String name;
      double salary;
      long hdate;
      long tdate;
  
     */

    public EmpleadoManager() {
        try {
            File mf = new File("company");
            mf.mkdir();
            rcods = new RandomAccessFile("company/codigo.emp", "rw");
            remps = new RandomAccessFile("company/empleado.emp", "rw");
            initCodes();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void initCodes() throws IOException {
        if (rcods.length() == 0) {
            rcods.writeInt(1);
        }
    }

    private int getCode() throws IOException {
        rcods.seek(0);
        int code = rcods.readInt();
        rcods.seek(0);
        rcods.writeInt(code + 1);
        return code;
    }

    public void addEmployee(String name, double salary) throws IOException {
        int code = getCode();
        remps.writeInt(code);
        remps.writeUTF(name);
        remps.writeDouble(salary);
        remps.writeLong(Calendar.getInstance().getTimeInMillis());
        remps.writeLong(0);
        createEmployeeFolder(code);
    }

    private String employeeFolder(int code) {
        return "company/empleado" + code;
    }

    private RandomAccessFile salesFilefor(int code) throws IOException {
        String dirPadre = employeeFolder(code);
        int yearActual = Calendar.getInstance().get(Calendar.YEAR);
        return new RandomAccessFile(dirPadre + "/ventas" + yearActual + ".emp", "rw");
    }

    private void createSaleFileFor(int code) throws IOException {
        RandomAccessFile ventas = salesFilefor(code);
        if (ventas.length() == 0) {
            for (int i = 0; i < 12; i++) {
                ventas.writeDouble(0);
                ventas.writeBoolean(false);
            }
        }
        ventas.close();
    }

    private void createEmployeeFolder(int code) throws IOException {
        File f = new File(employeeFolder(code));
        f.mkdir();
        createSaleFileFor(code);
    }

    public void employeeList() throws IOException {
        remps.seek(0);
        while (remps.getFilePointer() < remps.length()) {
            int code = remps.readInt();
            String name = remps.readUTF();
            double sal = remps.readDouble();
            Date fecha = new Date(remps.readLong());
            if (remps.readLong() == 0) {
                System.out.println(code + " " + name + " " + sal + " " + fecha);
            }
        }
    }

    private boolean isEmployeeActive(int code) throws IOException {
        remps.seek(0);
        while (remps.getFilePointer() < remps.length()) {
            int codeI = remps.readInt();
            long pos = remps.getFilePointer();
            remps.readUTF();
            remps.skipBytes(16);
            if (remps.readLong() == 0 && codeI == code) {
                remps.seek(pos);
                return true;
            }
        }
        return false;
    }

    public boolean fireEmployee(int code) throws IOException {
        if (isEmployeeActive(code)) {
            String name = remps.readUTF();
            remps.skipBytes(16);
            remps.writeLong(new Date().getTime());
            System.out.println("Despidiendo a " + name);
            return true;
        }
        return false;
    }

    public void addSaleToEmployee(int code, double monto) throws IOException {
        if (!isEmployeeActive(code)) {
            return;
        }
        createSaleFileFor(code);
        Calendar cal = Calendar.getInstance();
        int mes = cal.get(Calendar.MONTH);
        RandomAccessFile ventas = salesFilefor(code);
        ventas.seek(mes * 9L);
        double actual = ventas.readDouble();
        ventas.seek(mes * 9L);
        ventas.writeDouble(actual + monto);
        ventas.close();
    }

    public RandomAccessFile billsFilefor(int code) throws IOException {
        String dir = employeeFolder(code);
        return new RandomAccessFile(dir + "/recibos.emp", "rw");
    }

    public boolean isEmployeePayed(int code) throws IOException {
        RandomAccessFile ventas = salesFilefor(code);
        if (ventas.length() == 0) {
            ventas.close();
            return false;
        }
        Calendar cal = Calendar.getInstance();
        int mes = cal.get(Calendar.MONTH);
        ventas.seek(mes * 9L + 8);
        boolean pagado = ventas.readBoolean();
        ventas.close();
        return pagado;
    }

    public void payEmployee(int code) throws IOException {
        if (!isEmployeeActive(code) || isEmployeePayed(code)) {
            System.out.println("No se pudo pagar");
            return;
        }

        String name = remps.readUTF();
        double salario = remps.readDouble();

        Calendar cal = Calendar.getInstance();
        int mes = cal.get(Calendar.MONTH);
        int anio = cal.get(Calendar.YEAR);

        RandomAccessFile ventas = salesFilefor(code);
        ventas.seek(mes * 9L);
        double ventasMes = ventas.readDouble();

        double sueldo = salario + (ventasMes * 0.10);
        double deduccion = sueldo * 0.035;
        double total = sueldo - deduccion;

        RandomAccessFile recibos = billsFilefor(code);
        recibos.seek(recibos.length());
        recibos.writeLong(Calendar.getInstance().getTimeInMillis());
        recibos.writeDouble(sueldo);
        recibos.writeDouble(deduccion);
        recibos.writeInt(anio);
        recibos.writeInt(mes);

        ventas.seek(mes * 9L + 8);
        ventas.writeBoolean(true);

        ventas.close();
        recibos.close();

        System.out.println("Empleado " + name + " se le pago Lps. " + total);
    }

    public void printEmployee(int code) throws IOException {
        remps.seek(0);
        while (remps.getFilePointer() < remps.length()) {
            int cod = remps.readInt();
            String name = remps.readUTF();
            double sal = remps.readDouble();
            long hdate = remps.readLong();
            remps.readLong();

            if (cod == code) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                System.out.println("Codigo: " + cod);
                System.out.println("Nombre: " + name);
                System.out.println("Salario: " + (int) sal);
                System.out.println("Fecha de contratacion: " + sdf.format(new Date(hdate)));

                createSaleFileFor(code);
                RandomAccessFile ventas = salesFilefor(code);
                double totalAnual = 0;
                for (int i = 0; i < 12; i++) {
                    ventas.seek(i * 9L);
                    double monto = ventas.readDouble();
                    ventas.skipBytes(1);
                    totalAnual += monto;
                    System.out.println("Mes " + (i + 1) + " : " + (int) monto);
                }
                ventas.close();
                System.out.println("Total de ventas del año: " + (int) totalAnual);

                RandomAccessFile recibos = billsFilefor(code);
                int cont = (int) (recibos.length() / 32);
                recibos.close();
                System.out.println("Total de pagos realizados: " + cont);
                return;
            }
        }
    }
}
