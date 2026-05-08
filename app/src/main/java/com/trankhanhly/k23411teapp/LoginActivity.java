package com.trankhanhly.k23411teapp;

import android.app.AlarmManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    EditText edtUsername;
    EditText edtPassword;
    TextView textMessage;
    CheckBox cbSaveInfor;
    RadioButton radAdministrator, radEmployee;

    String name_share_ref="LoginInfor";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        addViews();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addViews() {
        edtUsername=findViewById(R.id.edtUserName);
        edtPassword=findViewById(R.id.edtPassword);
        textMessage=findViewById(R.id.textMessage);
        cbSaveInfor=findViewById(R.id.cbSaveInfor);
        radAdministrator=findViewById(R.id.radAdministrator);
        radEmployee=findViewById(R.id.radEmployee);

    }

    public void LoginSystem(View view) {
        String username=edtUsername.getText().toString();
        String pwd=edtPassword.getText().toString();
        if(username.equalsIgnoreCase("admin") && pwd.equals("123"))
        {
            SharedPreferences preferences=getSharedPreferences(name_share_ref, MODE_PRIVATE);
            SharedPreferences.Editor editor=preferences.edit();
            editor.putString("UserName",username);
            editor.putString("Password",pwd);
            boolean saved=cbSaveInfor.isChecked();
            editor.putBoolean("SAVED",saved);
            editor.commit();

            if(radAdministrator.isChecked())
            {
                Intent intent=new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
            }
            else
            {
                Intent intent=new Intent(LoginActivity.this, EmployeeManagementActivity.class);
                startActivity(intent);
            }
            textMessage.setText(getString(R.string.str_login_sucessfull));
        }
        else
        {
            textMessage.setText(getString(R.string.str_login_failed));
        }
    }

    public void ExitSystem(View view) {
        //finish();
        AlertDialog.Builder builder=new AlertDialog.Builder(LoginActivity.this);
        builder.setTitle("Xác nhận thoát");
        builder.setMessage("Bạn muốn thoát ứng dụng hả?");
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int i) {
                dialogInterface.cancel();
            }
        });
        AlertDialog dialog=builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences preferences=getSharedPreferences(name_share_ref,MODE_PRIVATE);
        String username=preferences.getString("UserName","");
        String password=preferences.getString("Password","");
        boolean saved=preferences.getBoolean("SAVED",false);
        if(saved)
        {
            edtUsername.setText(username);
            edtPassword.setText(password);
        }
        cbSaveInfor.setChecked(saved);
    }
}