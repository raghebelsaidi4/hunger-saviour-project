import { Injectable } from '@angular/core';
import {
  HttpRequest,
  HttpHandler,
  HttpEvent,
  HttpInterceptor,
  HttpResponse,
} from '@angular/common/http';
import { Observable, catchError, map, of, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { Router } from '@angular/router';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(
    private authService: AuthService,
    private router: Router,
  ) {}

  intercept(
    request: HttpRequest<unknown>,
    next: HttpHandler,
  ): Observable<HttpEvent<any>> {
    const token = this.authService.getToken();
    const isAuthRequest = request.url.includes('/users/');

    const outgoing =
      token && !isAuthRequest
        ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
        : request;

    return next.handle(outgoing).pipe(
      catchError((err) => {
        if (err.status === 401) {
          if (isAuthRequest) {
            this.authService.errorMessageSubject.next('Invalid Credentials');
          } else {
            this.authService.logout(); // token expired or invalid
          }
        } else if (err.status === 0 || err.status === 503) {
          this.router.navigate(['/auth/service-unavailable']);
        }
        return throwError(() => err);
      }),
    );
  }
}
