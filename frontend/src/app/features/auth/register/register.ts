import { Component, signal } from '@angular/core';
import { AbstractControl, FormControl, FormGroup, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { required } from '@angular/forms/signals';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { RouterLink } from '@angular/router';

@Component({
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule
  ],
  selector: 'app-register',
  styleUrl: './register.css',
  templateUrl: './register.html',
})
export class Register {

  hidePassword = signal(true);
  hideConfirmPassword = signal(true);

  registerForm = new FormGroup({
    
    firstName: new FormControl('',{
      nonNullable: true,
      validators: [Validators.required]
    }),

    lastName: new FormControl('',{
      nonNullable: true,
      validators: [Validators.required]
    }),

    email: new FormControl('',{
      nonNullable: true,
      validators: [
        Validators.required,
        Validators.email
      ]
    }),

    password: new FormControl('', {
      nonNullable: true,
      validators: [
        Validators.required,
        Validators.minLength(8)
      ]
    }),

    confirmPassword: new FormControl('', {
      nonNullable: true,
      validators: [
        Validators.required,
      ]
    })},{
      validators: passwordMatchValidator
    });

  togglePassword(): void {
    this.hidePassword.update((value) => !value);
  }

  toggleConfirmPassword(): void {
    this.hideConfirmPassword.update((value) => !value);
  }

  onSubmit(): void {
      if(this.registerForm.invalid) {
        this.registerForm.markAllAsTouched();
        return;
      }

      const formValue = this.registerForm.getRawValue();

      console.log('Registered Data:',
        {firstName: formValue.firstName,
        lastName: formValue.lastName,
        email: formValue.email}
      )
  }
}

export const passwordMatchValidator: ValidatorFn = 
(control: AbstractControl): ValidationErrors | null => {
  const password = control.get('password')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;

  return password === confirmPassword ? null : { passwordMismatch: true };
};
