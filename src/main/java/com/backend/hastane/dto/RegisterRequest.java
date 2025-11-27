package com.backend.hastane.dto;

import com.backend.hastane.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/* Lombok yerine manuel getter – service’te getEmail() vb. kullanılıyor */
public class RegisterRequest {

    @NotBlank private String firstName;
    @NotBlank private String lastName;

    @Email    private String email;
    @NotBlank private String password;

    private Role   role;          // PATIENT | DOCTOR
    private String department;    // yalnız doktorlar doldurur

    /* ---- getters & setters ---- */
    public String getFirstName()  { return firstName; }
    public void   setFirstName(String v){ firstName = v; }

    public String getLastName()   { return lastName; }
    public void   setLastName(String v){ lastName = v; }

    public String getEmail()      { return email;    }
    public void   setEmail(String v){ email = v; }

    public String getPassword()   { return password; }
    public void   setPassword(String v){ password = v; }

    public Role   getRole()       { return role; }
    public void   setRole(Role v) { role = v; }

    public String getDepartment() { return department; }
    public void   setDepartment(String v){ department = v; }
}
