package Shop;

import Account.BankAccount;
import Account.CreditAccount;
import Person.Person;
import Person.User;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Case que gestiona las operaciones de financiación de productos de la tienda fraccionando pagos y calculando
 * las cuotas mensuales automaticamente
 */
public class Financing implements Serializable {

    int id = 0;
    User user = null;
    BankAccount bankAccount = null;
    double price = 0.0;
    double fee = 0.0;
    int months = 0;
    LocalDate financingDate = null;
    LocalDate nextDate = null;
    LocalDate finalDate = null;
    ShopItem shopItem = null;
    private static final long serialVersionUID = 1L;

    /**
     * Consturcot de la clase, que genera una nueva operación de financiación
     * @param id identificador unico de la financiación
     * @param user usuario que financia una compra
     * @param bankAccount cuenta bancaria vincualda a la operacion
     * @param price precio total de la compra
     * @param fee cuota mensual
     * @param months meses que dura la financiación
     * @param date fecha de inicio de la operación
     * @param nextDate proxia fecha de cobro de la siguiente cuota
     * @param finalDate fecha de fin de la operación
     * @param shopItem producto financiado
     */
    public Financing(int id, User user, BankAccount bankAccount, double price, double fee, int months, LocalDate date, LocalDate nextDate, LocalDate finalDate, ShopItem shopItem) {
        this.id = id;
        this.user = user;
        this.bankAccount = bankAccount;
        this.price = price;
        this.fee = fee;
        this.months = months;
        this.financingDate = date;
        this.nextDate = nextDate;
        this.finalDate = finalDate;
        this.shopItem = shopItem;

    }

    /**
     * Metodo que crea registra y añade al sistema una nueva financiación. Calcula automaticamente el id las fechas
     * y las cuotas mensuales
     * @param currentUser
     * @param bankAccount
     * @param price
     * @param fee
     * @param months
     * @param persons
     * @param selectedItem
     */
    public static void newFinancing(User currentUser, BankAccount bankAccount, double price, double fee, int months, ArrayList<Person> persons, ShopItem selectedItem) {

        int id = newId(persons);

        LocalDate currentDate = LocalDate.now();
        LocalDate nextDate =  currentDate.plusMonths(1);
        LocalDate finalDate = currentDate.plusMonths(months);

        Financing newF = new Financing(id, currentUser, bankAccount, price, fee, months, currentDate, nextDate, finalDate, selectedItem);
        currentUser.getFinancingList().add(newF);

        System.out.println("Financing established successfully \n Info:");
        System.out.println("ID: " + id);
        System.out.println("Remaining: " + months + "\n Monthly Fee: " + fee);
        System.out.println("Next charge: " + nextDate);
        System.out.println("Finalization: " + finalDate);

    }

    /**
     * Metodo que genera un nuevo id unico auto incrementando valores previos
     * @param persons lista de todas las personas del sistema
     * @return int con el siguiente id disponible
     */
    public static int newId(ArrayList<Person> persons){

        int id = 0;
        for(Person person : persons){
            if(person instanceof User){
                User user = (User) person;
                if(!user.getFinancingList().isEmpty()){
                    for(Financing financing :  user.getFinancingList()){
                        if(financing.id > id){
                            id = financing.id;
                        }
                    }
                }
            }
        }
        id++;
        return id;
    }

    /**
     * Metodo que recorre todos los suarios en busqueda de financiación pendiente de cobro
     * @param persons lista de usuarios del sistema
     */
    public static void collectFinancing(ArrayList<Person> persons){

        LocalDate today = LocalDate.now();
        boolean successfullPayment = false;
        //array list con financiación totalmente saldada
        ArrayList<Financing> fToDelete = new ArrayList<>();

        for(Person person : persons){
            if(person instanceof User){
                User user = (User) person;
                if(!user.getFinancingList().isEmpty()){
                    fToDelete.clear();
                    for(Financing financing :  user.getFinancingList()){
                        if(financing.nextDate.equals(today)){
                            //si la cuenta es de credito le pasamos a la clase si el usuario es deudor
                            if(financing.bankAccount instanceof CreditAccount){
                                ((CreditAccount) financing.bankAccount).debtorUser(user.getDebtor());
                            }
                            successfullPayment = financing.bankAccount.financingPayment(financing.fee, financing);
                            if(successfullPayment) {
                                financing.price -= financing.fee;
                                financing.months--;
                                if(financing.months == 0){
                                    //si la financiación ha sido totalmente saldada la añadimos al array previo
                                    fToDelete.add(financing);
                                }
                                //si la financiación no esta totalmente saldada añadimos un mes a la siguiente fecha de pago
                                else{
                                    financing.nextDate = financing.nextDate.plusMonths(1);
                                }
                            }
                            //si falla algo simplemente añadimos un mes tanto al siguiente dia de cobro como a la fecha de finalización
                            else{
                                financing.nextDate = financing.nextDate.plusDays(1);
                                financing.finalDate = financing.finalDate.plusMonths(1);
                                //lo que diga el profe
                            }
                        }
                    }
                    //eliminamos de la lista de financiaciones del cliente todas las compras ya saldadas
                    user.getFinancingList().removeAll(fToDelete);
                }
            }
        }
    }

    /**
     * Metodo que muestra por consola todas las financiaciones del usuario y su estado
     * @param currentUser
     */
    public static void showFinancing(User currentUser){

        System.out.println("- - - Your Financings - - -");
        if(!currentUser.getFinancingList().isEmpty()) {
            for(Financing financing : currentUser.getFinancingList()){
                System.out.println("ID: " + financing.id);
                System.out.println("Item financed: "  + financing.shopItem.getName());
                System.out.println("Fee: " + financing.fee);
                System.out.println("Remaining: " + financing.price);
                System.out.println("Next Charge: " + financing.nextDate);
                System.out.println("Final payment: " + financing.finalDate);
                System.out.println("- - - - - - - - -");
            }
        }
        else{
            System.out.println("You dont have any financing operations yet");
        }
    }

    //Getters y setters
    public String getItem(){
        return this.shopItem.getName();
    }
}
