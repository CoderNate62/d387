// welcome.service.ts

import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class WelcomeService {
  constructor(private http: HttpClient) {}

  getWelcomeMessage(): Observable<any> {
    return this.http.get<any>('http://localhost:8080/');
  }
}
