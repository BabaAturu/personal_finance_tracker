package com.example.personalfinancetracker.backend.database;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Account;
import com.example.personalfinancetracker.backend.model.AppSettings;
import com.example.personalfinancetracker.backend.model.AuditLog;
import com.example.personalfinancetracker.backend.model.Budget;
import com.example.personalfinancetracker.backend.model.Category;
import com.example.personalfinancetracker.backend.model.Debt;
import com.example.personalfinancetracker.backend.model.Goal;
import com.example.personalfinancetracker.backend.model.Group;
import com.example.personalfinancetracker.backend.model.RecurringTransaction;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.model.User;
import java.util.concurrent.Executors;

@Database(entities = {Transaction.class, Budget.class, User.class, AppSettings.class, Group.class, AuditLog.class, RecurringTransaction.class, Account.class, Category.class, Goal.class, Debt.class}, version = 14, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract TransactionDao transactionDao();
    public abstract BudgetDao budgetDao();
    public abstract UserDao userDao();
    public abstract SettingsDao settingsDao();
    public abstract GroupDao groupDao();
    public abstract AuditLogDao auditLogDao();
    public abstract RecurringTransactionDao recurringTransactionDao();
    public abstract AccountDao accountDao();
    public abstract CategoryDao categoryDao();
    public abstract GoalDao goalDao();
    public abstract DebtDao debtDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "finance_database")
                    .fallbackToDestructiveMigration()
                    .addCallback(new Callback() {
                        @Override
                        public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            super.onCreate(db);
                            Executors.newSingleThreadExecutor().execute(() -> {
                                User defaultUser = new User("User", "user@example.com", "password", "", System.currentTimeMillis(), 0.0);
                                int userId = (int) getInstance(context).userDao().setUserProfile(defaultUser);
                                
                                // Initial Cash Account
                                Account cashAccount = new Account(userId, "Cash", "Physical money", "Cash", 0.0, 0.0, 0.0, false, "#4CAF50", "ETB", "None", R.drawable.cash);
                                getInstance(context).accountDao().insert(cashAccount);

                                // Initial CBE Account
                                Account cbeAccount = new Account(userId, "CBE", "Commercial Bank of Ethiopia", "CBE", 0.0, 0.0, 0.0, false, "#673AB7", "ETB", "None", R.drawable.cbe_logo);
                                getInstance(context).accountDao().insert(cbeAccount);

                                // Initial Telebirr Account
                                Account telebirrAccount = new Account(userId, "telebirr", "Telebirr mobile money", "telebirr", 0.0, 0.0, 0.0, false, "#2196F3", "ETB", "None", R.drawable.telebirr_logo);
                                getInstance(context).accountDao().insert(telebirrAccount);

                                CategoryDao catDao = getInstance(context).categoryDao();
                                // Income Categories
                                catDao.insert(new Category("Salary", android.R.drawable.ic_menu_gallery, true, "#4CAF50"));
                                catDao.insert(new Category("Reward", android.R.drawable.btn_star_big_on, true, "#FFC107"));
                                catDao.insert(new Category("Investment", android.R.drawable.ic_menu_send, true, "#2196F3"));
                                catDao.insert(new Category("Gift", android.R.drawable.ic_menu_myplaces, true, "#9C27B0"));
                                
                                // Expense Categories
                                catDao.insert(new Category("Food", android.R.drawable.ic_menu_gallery, false, "#F44336"));
                                catDao.insert(new Category("Transport", android.R.drawable.ic_menu_directions, false, "#03A9F4"));
                                catDao.insert(new Category("Shopping", android.R.drawable.ic_menu_send, false, "#E91E63"));
                                catDao.insert(new Category("Health", android.R.drawable.ic_menu_view, false, "#00BCD4"));
                                catDao.insert(new Category("Entertainment", android.R.drawable.ic_menu_slideshow, false, "#FF9800"));
                            });
                        }
                    })
                    .build();
        }
        return instance;
    }
}
