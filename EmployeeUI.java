import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.util.List;

public class EmployeeUI extends JFrame {

    // Form fields
    private JTextField idField, nameField, jobField, salaryField;

    // Table
    private JTable table;
    private DefaultTableModel model;

    // DAO
    private EmployeeDAO dao;

    // Search
    private JTextField searchField;
    private JComboBox<String> columnBox;

    // Pagination
    private int currentPage = 1;
    private int pageSize = 10;
    private int totalPages = 1;
    private JLabel pageLabel;
    private String currentSortColumn = "id";
    private String currentSortOrder = "asc";

    public EmployeeUI() {
        setTitle("Employee Management System");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(createFormPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createSearchPanel(), BorderLayout.SOUTH);

        // Initialize DAO
        try {
            dao = new EmployeeDAO(DBConnection.getConnection());
            loadEmployeesFromDB();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Database connection failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        setVisible(true);
    }

    // ================= FORM PANEL =================
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Employee Form"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField = new JTextField(); idField.setEditable(false);
        nameField = new JTextField();
        jobField = new JTextField();
        salaryField = new JTextField();

        // Labels + fields
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("ID"), gbc); gbc.gridx = 1; panel.add(idField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Name"), gbc); gbc.gridx = 1; panel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Job Title"), gbc); gbc.gridx = 1; panel.add(jobField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Salary"), gbc); gbc.gridx = 1; panel.add(salaryField, gbc);

        // Buttons
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton exportBtn = new JButton("Export CSV");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(addBtn);
        btnPanel.add(updateBtn);
        btnPanel.add(deleteBtn); 
        btnPanel.add(clearBtn);
        btnPanel.add(exportBtn); 

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; panel.add(btnPanel, gbc);

        // Actions
        addBtn.addActionListener(e -> addEmployee());
        updateBtn.addActionListener(e -> updateEmployee());
        deleteBtn.addActionListener(e -> deleteEmployee());
        clearBtn.addActionListener(e -> clearForm());
        exportBtn.addActionListener(e -> exportCSV());

        return panel;
    }

    // ================= TABLE PANEL =================
    private JScrollPane createTablePanel() {
        model = new DefaultTableModel(new Object[]{"ID", "Name", "Job Title", "Salary"}, 0);
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Load row into form on selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                loadSelectedRowIntoForm();
            }
        });

        // Sorting
        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = table.columnAtPoint(e.getPoint());
                currentSortColumn = table.getColumnName(col).toLowerCase().replace(" ", "_");
                currentSortOrder = currentSortOrder.equals("asc") ? "desc" : "asc";
                loadEmployeesFromDB();
            }
        });

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Pagination controls
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton firstBtn = new JButton("<< First");
        JButton prevBtn = new JButton("< Prev");
        JButton nextBtn = new JButton("Next >");
        JButton lastBtn = new JButton("Last >>");
        pageLabel = new JLabel("Page 1");

        paginationPanel.add(firstBtn); paginationPanel.add(prevBtn);
        paginationPanel.add(pageLabel); paginationPanel.add(nextBtn);
        paginationPanel.add(lastBtn);

        // Pagination actions
        firstBtn.addActionListener(e -> { currentPage = 1; loadEmployeesFromDB(); });
        prevBtn.addActionListener(e -> { if(currentPage>1) currentPage--; loadEmployeesFromDB(); });
        nextBtn.addActionListener(e -> { if(currentPage<totalPages) currentPage++; loadEmployeesFromDB(); });
        lastBtn.addActionListener(e -> { currentPage = totalPages; loadEmployeesFromDB(); });

        tablePanel.add(paginationPanel, BorderLayout.SOUTH);
        return new JScrollPane(tablePanel);
    }

    // ================= SEARCH PANEL =================
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        String[] columns = {"Name", "Job Title", "Salary"};
        columnBox = new JComboBox<>(columns);
        searchField = new JTextField(15);
        JButton searchBtn = new JButton("Search");
        JButton clearSearchBtn = new JButton("Clear");

        searchPanel.add(new JLabel("Search by:"));
        searchPanel.add(columnBox); searchPanel.add(searchField);
        searchPanel.add(searchBtn); searchPanel.add(clearSearchBtn);

        searchBtn.addActionListener(e -> searchEmployees());
        clearSearchBtn.addActionListener(e -> { searchField.setText(""); currentPage=1; loadEmployeesFromDB(); });

        return searchPanel;
    }

    // ================= ADD =================
    private void addEmployee() {
        String name = nameField.getText().trim();
        String job = jobField.getText().trim();
        String salaryText = salaryField.getText().trim();
        if(name.isEmpty()||job.isEmpty()||salaryText.isEmpty()){ JOptionPane.showMessageDialog(this,"All fields are required","Validation Error",JOptionPane.ERROR_MESSAGE); return; }
        double salary; 
        try {
            salary = Double.parseDouble(salaryText); if(salary<=0) throw new NumberFormatException(); 
        } 
        catch(Exception e){ 
            JOptionPane.showMessageDialog(this,"Salary must be positive","Validation Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        try { Employee emp = new Employee(name, job, salary);
            dao.insertEmployee(emp); 
            loadEmployeesFromDB();
            clearForm(); 
        } 
        catch(Exception e){ 
            JOptionPane.showMessageDialog(this,"Failed to add employee: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
    }

    // ================= UPDATE =================
    private void updateEmployee() {
        int row = table.getSelectedRow(); if(row==-1){ JOptionPane.showMessageDialog(this,"Select a row to update","No selection",JOptionPane.WARNING_MESSAGE); return; }
        String name=nameField.getText().trim(); String job=jobField.getText().trim(); String salaryText=salaryField.getText().trim();
        if(name.isEmpty()||job.isEmpty()||salaryText.isEmpty()){ JOptionPane.showMessageDialog(this,"All fields are required","Validation Error",JOptionPane.ERROR_MESSAGE); return; }
        double salary; try{ salary=Double.parseDouble(salaryText); if(salary<=0) throw new NumberFormatException(); } catch(Exception e){ JOptionPane.showMessageDialog(this,"Salary must be positive","Validation Error",JOptionPane.ERROR_MESSAGE); return; }
        int id=Integer.parseInt(idField.getText());
        try{ Employee emp=new Employee(id,name,job,salary); dao.updateEmployee(emp); loadEmployeesFromDB(); clearForm(); } catch(Exception e){ JOptionPane.showMessageDialog(this,"Failed to update employee: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
    }

    // ================= DELETE =================
    private void deleteEmployee() {
        int row = table.getSelectedRow(); if(row==-1){ JOptionPane.showMessageDialog(this,"Select a row to delete","No selection",JOptionPane.WARNING_MESSAGE); return; }
        int confirm = JOptionPane.showConfirmDialog(this,"Are you sure you want to delete this employee?","Confirm Delete",JOptionPane.YES_NO_OPTION);
        if(confirm!=JOptionPane.YES_OPTION) return;
        int id=Integer.parseInt(idField.getText());
        try{ 
            dao.deleteEmployee(id);
            loadEmployeesFromDB();
            clearForm(); 
        } catch(Exception e){ 
            JOptionPane.showMessageDialog(this,"Failed to delete employee: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); 
        }
    }

    // ================= LOAD ROW =================
    private void loadSelectedRowIntoForm(){
        int row = table.getSelectedRow(); if(row==-1) return;
        idField.setText(table.getValueAt(row,0).toString());
        nameField.setText(table.getValueAt(row,1).toString());
        jobField.setText(table.getValueAt(row,2).toString());
        salaryField.setText(table.getValueAt(row,3).toString());
    }

    // ================= CLEAR FORM =================
    private void clearForm(){ idField.setText(""); nameField.setText(""); jobField.setText(""); salaryField.setText(""); table.clearSelection(); }

    // ================= LOAD EMPLOYEES =================
    private void loadEmployeesFromDB() {
    try {
        // Safety: defaults if sorting/filter not set yet
        if (currentSortColumn == null || currentSortColumn.isEmpty()) currentSortColumn = "id";
        if (currentSortOrder == null || currentSortOrder.isEmpty()) currentSortOrder = "ASC";

        // Safety: currentPage bounds
        if (currentPage < 1) currentPage = 1;
        if (currentPage > totalPages) currentPage = totalPages == 0 ? 1 : totalPages;

        int offset = (currentPage - 1) * pageSize;
        if (offset < 0) offset = 0;

        List<Employee> employees = dao.getEmployees(offset, pageSize, currentSortColumn, currentSortOrder);

        // Clear table first
        model.setRowCount(0);

        // Fill table
        for (Employee emp : employees) {
            model.addRow(new Object[]{emp.getId(), emp.getName(), emp.getJobTitle(), emp.getSalary()});
        }

        pageLabel.setText("Page " + currentPage + " / " + totalPages);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Failed to load employees: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
    // ================= SEARCH =================
    private void searchEmployees(){
        String column = columnBox.getSelectedItem().toString().toLowerCase().replace(" ","_");
        String value = searchField.getText().trim();
        if(value.isEmpty()){ JOptionPane.showMessageDialog(this,"Enter search value","Validation",JOptionPane.WARNING_MESSAGE); return; }
        try{ List<Employee> results = dao.searchEmployees(column,value); model.setRowCount(0); for(Employee emp:results) model.addRow(new Object[]{emp.getId(), emp.getName(), emp.getJobTitle(), emp.getSalary()}); } catch(Exception e){ JOptionPane.showMessageDialog(this,"Search failed: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
    }

    // ================= EXPORT CSV =================
    private void exportCSV() {
        if(model.getRowCount()==0){ JOptionPane.showMessageDialog(this,"No data to export","Info",JOptionPane.INFORMATION_MESSAGE); return; }
        JFileChooser fileChooser=new JFileChooser(); fileChooser.setDialogTitle("Save CSV"); int sel=fileChooser.showSaveDialog(this);
        if(sel==JFileChooser.APPROVE_OPTION){
            try(FileWriter csv=new FileWriter(fileChooser.getSelectedFile()+".csv")){
                for(int i=0;i<model.getColumnCount();i++){ csv.append(model.getColumnName(i)); if(i<model.getColumnCount()-1) csv.append(","); } csv.append("\n");
                for(int i=0;i<model.getRowCount();i++){ for(int j=0;j<model.getColumnCount();j++){ csv.append(model.getValueAt(i,j).toString()); if(j<model.getColumnCount()-1) csv.append(","); } csv.append("\n"); }
                JOptionPane.showMessageDialog(this,"Data exported successfully!","Success",JOptionPane.INFORMATION_MESSAGE);
            }catch(Exception e){ JOptionPane.showMessageDialog(this,"Failed to export CSV: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
        }
    }
    
    // ================= MAIN =================
    public static void main(String[] args){ SwingUtilities.invokeLater(EmployeeUI::new); }
}
