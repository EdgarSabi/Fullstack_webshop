import {inject} from '@angular/core';
import {LoginService} from '../services/login.service';
import {HttpErrorResponse, HttpEvent, HttpHandlerFn, HttpRequest} from '@angular/common/http';
import {catchError, Observable, switchMap, throwError} from 'rxjs';

// export function authInterceptor ( req: HttpRequest<unknown>, next: HttpHandlerFn ) {
//   const loginService = inject(LoginService);
//   const authToken = loginService.getAuthToken();
//
//   if(authToken != null) {
//     const newRequest = req.clone({
//       headers: req.headers.set('Authorization', `Bearer ${authToken} ` ),
//     })
//     return next(newRequest);
//   }
//   return next(req);
// }

export function authInterceptor(
    req: HttpRequest<unknown>,
    next: HttpHandlerFn
): Observable<HttpEvent<unknown>> {
  const loginService = inject(LoginService);
  const authToken = loginService.getAuthToken();

  let authReq = req;

  if (authToken) {
    authReq = req.clone({
      headers: req.headers.set('Authorization', `Bearer ${authToken}`)
    });
  }

  return next(authReq).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401 && loginService.getRefreshToken()) {
          // Attempt to refresh token
          return loginService.refreshAccessToken().pipe(
              switchMap(() => {
                const newAuthToken = loginService.getAuthToken();
                if (newAuthToken) {
                  const retryReq = req.clone({
                    headers: req.headers.set(
                        'Authorization',
                        `Bearer ${newAuthToken}`
                    )
                  });
                  return next(retryReq);
                } else {
                  loginService.logout();
                  return throwError(() => error); // 👈 Propagate the original 401 error
                }
              }),
              catchError(refreshErr => {
                loginService.logout();
                return throwError(() => refreshErr); // 👈 Propagate refresh failure
              })
          );
        }

        return throwError(() => error); // 👈 Propagate other errors
      })
  );
}
