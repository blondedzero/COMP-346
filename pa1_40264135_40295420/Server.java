
import java.util.Scanner;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.InputMismatchException;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/** Server class
 *
 * @author Kerly Titus
 */

public class Server implements Runnable {
    public static boolean USE_YIELD = false;
    private static final boolean DEBUG = false;

    public static long serverTime = 0;

	int numberOfTransactions;         /* Number of transactions handled by the server */
	int numberOfAccounts;             /* Number of accounts stored in the server */
	int maxNbAccounts;                /* maximum number of transactions */
	Transactions transaction;         /* Transaction being processed */
	Network objNetwork;               /* Server object to handle network operations */
	Accounts [] account;              /* Accounts to be accessed or updated */
  
    /** 
     * Constructor method of Client class
     * 
     * @return 
     * @param
     */
    Server()
    {
      System.out.println("\n Initializing the server ...");
      numberOfTransactions = 0;
      numberOfAccounts = 0;
      maxNbAccounts = 100;
      transaction = new Transactions();
      account = new Accounts[maxNbAccounts];
      objNetwork = new Network("server");
      System.out.println("\n Inializing the Accounts database ...");
      initializeAccounts( );
      System.out.println("\n Connecting server to network ...");
      if (!(objNetwork.connect(objNetwork.getServerIP())))
      {
        System.out.println("\n Terminating server application, network unavailable");
        System.exit(0);
      }
    }
  
    /** 
     * Accessor method of Server class
     * 
     * @return numberOfTransactions
     * @param
     */
     public int getNumberOfTransactions()
     {
         return numberOfTransactions;
     }
         
    /** 
     * Mutator method of Server class
     * 
     * @return 
     * @param nbOfTrans
     */
     public void setNumberOfTransactions(int nbOfTrans)
     { 
         numberOfTransactions = nbOfTrans;
     }

    /** 
     * Accessor method of Server class
     * 
     * @return numberOfAccounts
     * @param
     */
     public int getNumberOfAccounts()
     {
         return numberOfAccounts;
     }
         
    /** 
     * Mutator method of Server class
     * 
     * @return 
     * @param nbOfAcc
     */
     public void setNumberOfAccounts(int nbOfAcc)
     { 
         numberOfAccounts = nbOfAcc;
     }
         
     /** 
      * Accessor method of Server class
      * 
      * @return maxNbAccounts
      * @param
      */
      public int getMaxNbAccounts()
      {
          return maxNbAccounts;
      }
          
     /** 
      * Mutator method of Server class
      * 
      * @return 
      * @param nbOfAcc
      */
      public void setMaxNbAccounts(int nbOfAcc)
      { 
    	  maxNbAccounts = nbOfAcc;
      }
      private void spin() {
    if (USE_YIELD) {
        Thread.yield();
    } else {
        try { Thread.sleep(0); } catch (InterruptedException e) {}
        }
    }
    /** 
     * Initialization of the accounts from an input file
     * 
     * @return 
     * @param
     */  
     public void initializeAccounts()
     {
        Scanner inputStream = null; /* accounts input file stream */
        int i = 0;                  /* index of accounts array */
        
        try
        {
         inputStream = new Scanner(new FileInputStream("account.txt"));
        }
        catch(FileNotFoundException e)
        {
            System.out.println("File account.txt was not found");
            System.out.println("or could not be opened.");
            System.exit(0);
        }
        while (inputStream.hasNextLine())
        {
            try
            {   account[i] = new Accounts();
                account[i].setAccountNumber(inputStream.next());    /* Read account number */
                account[i].setAccountType(inputStream.next());      /* Read account type */
                account[i].setFirstName(inputStream.next());        /* Read first name */
                account[i].setLastName(inputStream.next());         /* Read last name */
                account[i].setBalance(inputStream.nextDouble());    /* Read account balance */                
            }
            catch(InputMismatchException e)
            {
                System.out.println("Line " + i + "file account.txt invalid input");
                System.exit(0);
            }
            i++;
        }
        setNumberOfAccounts(i);			/* Record the number of accounts processed */
        
        if (DEBUG) System.out.println("\n DEBUG : Server.initializeAccounts() " + getNumberOfAccounts() + " accounts processed");
        
        inputStream.close( );
     }
         
    /** 
     * Find and return the index position of an account 
     * 
     * @return account index position or -1
     * @param accNumber
     */
     public int findAccount(String accNumber)
     {
         int i = 0;
         
         /* Find account */
         while ( !(account[i].getAccountNumber().equals(accNumber)))
             i++;
         if (i == getNumberOfAccounts())
             return -1;
         else
             return i;
     }
     
     /************************************************************************************************************************************************
  	 * TO DO : if the network input or output buffer is empty then yield the cpu using the Java method Thread.yield(); first try with busy-waiting	 *
  	 *************************************************************************************************************************************************/

    /** 
     * Processing of the transactions
     * 
     * @return 
     * @param trans
     */
     public boolean processTransactions(Transactions trans)
{
    int accIndex;
    double newBalance;

    // Keep processing until client disconnects AND input buffer is empty
    while (true)
    {
        //if input buffer is empty, yield (and also stop if client disconnected)
        while (objNetwork.getInBufferStatus().equals("empty") &&
               !objNetwork.getClientConnectionStatus().equals("disconnected"))
        {
            spin();
        }

        //if client disconnected AND nothing left to process, we break
        if (objNetwork.getClientConnectionStatus().equals("disconnected") &&
            objNetwork.getInBufferStatus().equals("empty"))
        {
            break;
        }

        //if there is something, take it
        if (!objNetwork.getInBufferStatus().equals("empty"))
        {
            objNetwork.transferIn(trans);

            accIndex = findAccount(trans.getAccountNumber());

            if (trans.getOperationType().equals("DEPOSIT"))
            {
                newBalance = deposit(accIndex, trans.getTransactionAmount());
                trans.setTransactionBalance(newBalance);
                trans.setTransactionStatus("done");
            }
            else if (trans.getOperationType().equals("WITHDRAW"))
            {
                newBalance = withdraw(accIndex, trans.getTransactionAmount());
                trans.setTransactionBalance(newBalance);
                trans.setTransactionStatus("done");
            }
            else if (trans.getOperationType().equals("QUERY"))
            {
                newBalance = query(accIndex);
                trans.setTransactionBalance(newBalance);
                trans.setTransactionStatus("done");
            }

            // Wait if output buffer is full
            while (objNetwork.getOutBufferStatus().equals("full"))
            {
                spin();
            }

            objNetwork.transferOut(trans);
            setNumberOfTransactions(getNumberOfTransactions() + 1);
        }
    }

    if (DEBUG) System.out.println("\n DEBUG : Server.processTransactions() - " + getNumberOfTransactions() + " transactions processed");
    return true;
}

         
    /** 
     * Processing of a deposit operation in an account
     * 
     * @return balance
     * @param i, amount
     */
     public double deposit(int i, double amount)
     {  double curBalance;      /* Current account balance */
        
        curBalance = account[i].getBalance( );          /* Get current account balance */
        account[i].setBalance(curBalance + amount);     /* Deposit amount in the account */
        return account[i].getBalance ();                /* Return updated account balance */
     }
         
    /**
     *  Processing of a withdrawal operation in an account
     * 
     * @return balance
     * @param i, amount
     */
     public double withdraw(int i, double amount)
     {  double curBalance;      /* Current account balance */
        
        curBalance = account[i].getBalance( );          /* Get current account balance */
        account[i].setBalance(curBalance - amount);     /* Withdraw amount in the account */
        return account[i].getBalance ();                /* Return updated account balance */
     }

    /**
     *  Processing of a query operation in an account
     * 
     * @return balance
     * @param i
     */
     public double query(int i)
     {  double curBalance;      /* Current account balance */
        
        curBalance = account[i].getBalance( );          /* Get current account balance */
        return curBalance;                              /* Return current account balance */
     }
         
     /**
      *  Create a String representation based on the Server Object
     * 
     * @return String representation
     */
     public String toString() 
     {	
    	 return ("\n server IP " + objNetwork.getServerIP() + "connection status " + objNetwork.getServerConnectionStatus() + "Number of accounts " + getNumberOfAccounts());
     }
    /**
     * Code for the run method
     * 
     * @return 
     * @param
     */
    public void run()
    {   Transactions trans = new Transactions();
    	long serverStartTime, serverEndTime;
    	
    	serverStartTime = System.currentTimeMillis();
        processTransactions(trans);
        serverEndTime = System.currentTimeMillis();
        
        serverTime = serverEndTime - serverStartTime;
         // Disconnect server after it finishes processing
        objNetwork.disconnect(objNetwork.getServerIP());
    }
}

