import { Routes } from '@angular/router';
import { Home } from './features/home/home';

export const routes: Routes = [
    {
        path: '',
        loadComponent: () => import('./features/home/home')
        .then((m) => m.Home)
    },
    {
        path: 'register',
        loadComponent: () => import('./features/auth/register/register')
        .then((m) => m.Register)
    },
    {
        path: 'login',
        loadComponent: () => import('./features/auth/login/login')
        .then((m) => m.Login)
    },
    {
        path: '**',
        redirectTo: ''
    }
];
