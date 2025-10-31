 Expense Tracker App

A modern and colorful **Expense Tracker Android App** built using **Java** and **SQLite**, designed to help users easily manage, analyze, and export their daily and monthly expenses.  
This project focuses on both **functionality and modern UI design** using **Material Design 3 components**.



 Features

 Authentication
-  Login & Signup pages with input validation
-  User credentials securely stored in SQLite

 Home Dashboard
- Clean, colorful **Material Dashboard** with quick actions:
  - Add Expense  
  - View Expenses  
  - Add Category  
  - Export Monthly Report  

 Add Expense
- Input amount, date, category, and payment mode (Cash / Card / UPI)
- Uses **Material Date Picker** and **Dropdown menus**
- Smooth, modern layout with rounded fields and FAB save button

 View Expenses
- Filter expenses **by month and year**
- Displayed in a clean **RecyclerView** table format
- View **past month records**
- Visual summary using optional **Pie / Bar charts**

 Add Category
- Add and manage your expense categories
- Categories stored locally in SQLite
- Prevents duplicate entries

 Export Reports
- Export monthly expenses to **CSV or PDF**
- Stored locally in device storage

---

 Modern UI / UX Design
- Built with **Material 3 Design**
- Gradient backgrounds and rounded cards
- Consistent color palette across all pages
- Animated splash screen with logo
- Smooth transitions and button animations
- Responsive layouts for all screen sizes





 Database Schema

 Tables
1. **users**
   - `id` (INTEGER, PRIMARY KEY)
   - `username`
   - `email`
   - `password`

2. **categories**
   - `id` (INTEGER, PRIMARY KEY)
   - `name`
   - `user_id` (FOREIGN KEY)

3. **expenses**
   - `id` (INTEGER, PRIMARY KEY)
   - `user_id` (FOREIGN KEY)
   - `amount`
   - `category_id` (FOREIGN KEY)
   - `date`
   - `payment_mode`

---

## 🛠️ Installation & Setup

1. **Clone this repository**
   ```bash
   git clone https://github.com/YourUsername/ExpenseTrackerApp.git
