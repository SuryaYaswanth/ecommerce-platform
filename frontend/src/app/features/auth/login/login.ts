import { Component, signal } from '@angular/core';
import { email, form, required, submit, FormField } from '@angular/forms/signals';

@Component({
  imports: [FormField],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {

  hidePassword = signal(true);

  loginModel = signal({
    email: '',
    password: ''
  });

  loginForm = form(this.loginModel, path => {
    required(path.email, {
      message: 'Email is required'
    });

    email(path.email, {
      message: 'Invalid email format'
    });

    required(path.password, {
      message: 'Password is required'
    });
    
  });

  togglePassword(): void {
    this.hidePassword.update(hide => !hide);
  }

  async onSubmit(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.loginForm, async () => {
      const credentials = this.loginModel();

      console.log('Login form submitted', {
        email: credentials.email,
      });
    });
  }
}
