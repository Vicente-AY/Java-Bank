package Shop;

import Account.*;
import Person.Person;
import Person.User;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Case que gestiona las compras de la tienda a los usuarios una vez seleccionan el producto deseado
 */
public class Buy {

    Scanner sc = new Scanner(System.in);
    double cashbackLimit = 250;
    double cashbackPercentage = 0.02;

    /**
     * Metodo que guia al usuariao entre los diferentes metodos de pago de la tienda
     * @param currentUser
     * @param selectedItem
     */
    public void menu(User currentUser, ShopItem selectedItem, ArrayList<Person> persons){

        int option = 0;
        while(true){
            try {
                System.out.println("Select the payment option");
                System.out.println("1. Bank Account | 2. Card | 3. Bizum");
                option = sc.nextInt();
                sc.nextLine();
                switch (option) {
                    case 1:
                        bankAccountPayment(currentUser, selectedItem, persons);
                        return;
                    case 2:
                        cardPayment(currentUser, selectedItem, persons);
                        return;
                    case 3:
                        bizumPayment();
                        return;
                    case 4:
                        System.out.println("Cancelling Operation");
                        return;
                    default:
                        System.out.println("Invalid option");
                }
            }
            catch (InputMismatchException e) {
                System.err.println("Please enter a number");
            }
        }
    }

    /**
     * Metodo que permite al usuario pagar en la tienda atraves de su cuenta bancaria
     * @param currentUser usuario actual utilizando la tienda
     * @param selectedItem articulo que el usuario desea comprar
     */
    public void bankAccountPayment(User currentUser, ShopItem selectedItem, ArrayList<Person> persons){

        BankAccount selectedBankAccount = null;
        System.out.println("Please select the Bank account you want to pay with");

        //accedemos y mostramos todas sus cuentas bancarias para que el usuario escoja
        for(int i = 0; i < currentUser.getBankAccounts().size(); i++) {
            if(currentUser.getBankAccounts().get(i) instanceof DebitAccount){
                System.out.println("Option " + (i + 1) + ": "+ currentUser.getBankAccounts().get(i).getAccNumber()
                                  + " Balance: " + currentUser.getBankAccounts().get(i).getBalance());
            }
            else if(currentUser.getBankAccounts().get(i) instanceof CreditAccount){
                System.out.println("Option " + (i + 1) + ": " + currentUser.getBankAccounts().get(i).getAccNumber()
                                  +  " Balance: " + currentUser.getBankAccounts().get(i).getBalance()
                                  + " Avaiable Credit: " + ((CreditAccount) currentUser.getBankAccounts().get(i)).getAvailableCredit());
            }
        }

        int option = 0;
        while(true) {
            try {
                option = sc.nextInt();
                sc.nextLine();
                break;
            }
            catch (InputMismatchException e) {
                System.err.println("Please enter a number");
            }
        }

        selectedBankAccount = currentUser.getBankAccounts().get(option -1);

        //le preguntamos al usuario si desea financiar la compra
        boolean cont = true;
        while(cont) {
            try {
                System.out.println("Do you want to finance your purchase? (1. Yes | 2. No)");
                int finance = sc.nextInt();
                sc.nextLine();
                switch (finance) {
                    case 1:
                        financing(currentUser, selectedBankAccount, selectedItem, persons);
                        cont = false;
                        break;
                    case 2:
                        selectedBankAccount.shopPayment(selectedItem.getPrice(), selectedItem);
                        //si la operación pasa de un precio hacemos cashback al usuario a la cuenta seleccionada para la operación
                        if(selectedItem.price > cashbackLimit){
                            double cashback = Math.round((selectedItem.price * cashbackPercentage) *100.0) /100.0;
                            selectedBankAccount.setBalance(selectedBankAccount.getBalance() + cashback);
                            System.out.println("You have recieved a cashback of: " + cashback + " Thank you for trusting JavaShop");
                        }
                        cont = false;
                        break;
                    default:
                        System.out.println("Invalid option");
                        break;
                }
            }
            catch(InputMismatchException e){
                System.out.println("Please enter a number");
                sc.nextLine();
            }
        }
    }

    /**
     * Metodo que permite pagar con tarjeta bancaria
     * @param currentUser usuario actual utilizando la tienda
     * @param selectedItem articulo elegido por el usuario
     */
    public void cardPayment(User currentUser, ShopItem selectedItem, ArrayList<Person> persons){

        ArrayList<Card> cards = new ArrayList<>();

        //guardamos las todas las tarjetas del usuario para mostrarlas
        System.out.println("Please select the card you want to pay with");
        for(int i = 0; i < currentUser.getBankAccounts().size(); i++){
            if(!currentUser.getBankAccounts().get(i).getCards().isEmpty()){
                for(Card c : currentUser.getBankAccounts().get(i).getCards()){
                    cards.add(c);
                }
            }
        }

        //si no tiene tarjetas lo mostramos por pantalla
        if(cards.isEmpty()){
            System.out.println("You dont have any card");
            return;
        }

        for(int i = 0; i < cards.size(); i++){
            System.out.println("Option " + (i + 1) + " :" + cards.get(i).getCardNumber());
        }
        int option = 0;
        while(true) {
            try {
                option = sc.nextInt();
                sc.nextLine();
                break;
            }
            catch (InputMismatchException e) {
                System.err.println("Please enter a number");
            }
        }

        Card selectedCard = cards.get(option -1);

        //Preguntamos al usuario si desea financiar su compra
        boolean cont = true;
        while(cont) {
            try {
                System.out.println("Do you want to finance your purchase? (1. Yes | 2. No)");
                int finance = sc.nextInt();
                sc.nextLine();
                switch (finance) {
                    case 1:
                        financing(currentUser, selectedCard.getAssociatedAccount(), selectedItem, persons);
                        cont = false;
                        break;
                    case 2:
                        selectedCard.cardPayment(selectedItem.getPrice(), selectedItem, selectedCard);
                        //si la operación pasa de un precio hacemos cashback al usuario a la cuenta seleccionada para la operación
                        if(selectedItem.price > cashbackLimit){
                            double cashback = Math.round((selectedItem.price * cashbackPercentage) *100.0) /100.0;
                            selectedCard.getAssociatedAccount().setBalance(selectedCard.getAssociatedAccount().getBalance() + cashback);
                            System.out.println("You have recieved a cashback of: " + cashback + " Thank you for trusting JavaShop");
                        }
                        cont = false;
                        break;
                    default:
                        System.out.println("Invalid option");
                        break;
                }
            }
            catch(InputMismatchException e){
                System.out.println("Please enter a number");
                sc.nextLine();
            }
        }
    }

    /**
     * Metodo que permite el pago con el telefono
     */
    public void bizumPayment(){

        System.out.println("Introduce de phone numer you want to pay with");

        try{
            //pedimos al usuario un numero de telefono de 9 digitos
            String number =  sc.nextLine();
            while(number.length() != 9){
                System.out.println("Please enter a valid phone number (9 digits)");
                number = sc.nextLine();
            }
        } catch (InputMismatchException e) {
            System.out.println(e.getMessage());
            sc.nextLine();
        }
        System.out.println("Purchase completed successfully");
    }

    /**
     * Metodo menú donde el usuario elige las condiciones de la financiación
     * @param currentUser usuario actual usando la tienda
     * @param bankAccount cuenta bancaria seleccionada por el usuario
     * @param selectedItem producto seleccionado por el usuario
     * @param persons Lista con todos los usuarios del sistema
     */
    public void financing(User currentUser, BankAccount bankAccount, ShopItem selectedItem, ArrayList<Person> persons){

        int months = 0;
        int option = 0;

        //El usuario selecciona cuantos meses desea financiar la operación
        boolean cont = true;
        while(cont) {
            try {
                System.out.println("Enter the months you want to finance");
                System.out.println("1. 3 Months | 2. 6 Months | 3. 12 Months");
                option = sc.nextInt();
                sc.nextLine();
                switch (option) {
                    case 1:
                        months = 3;
                        cont = false;
                        break;
                    case 2:
                        months = 6;
                        cont = false;
                        break;
                    case 3:
                        months = 12;
                        cont = false;
                        break;
                    default:
                        System.out.println("Invalid option");
                        break;
                }
            }
            catch(InputMismatchException e){
                System.out.println("Please enter a number");
                sc.nextLine();
            }
        }

        double price = selectedItem.price;

        double fee = Math.round((price / months) * 100.0) / 100.0;

        System.out.println("First fee will be charged now");
        bankAccount.shopPayment(fee, selectedItem);

        //si la operación pasa de un precio hacemos cashback al usuario a la cuenta seleccionada para la operación
        if(price > cashbackLimit){
            double cashback = Math.round((price * cashbackPercentage) *100.0) /100.0;
            bankAccount.setBalance(bankAccount.getBalance() + cashback);
            System.out.println("You have recieved a cashback of: " + cashback + " Thank you for trusting JavaShop");
        }

        double remaining = price - fee;
        months--;

        Financing.newFinancing(currentUser, bankAccount, remaining, fee, months, persons, selectedItem);
    }
}
