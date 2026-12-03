
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

const API = 'http://localhost:8080/api';

export interface User {
  token: string;
  userId: number;
  fullName: string;
  email: string;
  role: 'CLAIMANT' | 'OFFICER' | 'ADMIN';
}

export interface Claim {
  id: number;
  referenceNumber: string;
  claimantName: string;
  claimantEmail: string;
  assignedOfficer?: string;
  type: string;
  status: string;
  incidentDescription: string;
  incidentDate: string;
  estimatedAmount: number;
  approvedAmount?: number;
  decisionReason?: string;
  additionalInformation?: string;
  createdAt: string;
}

export interface OfficerOption {
  id: number;
  fullName: string;
  email: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {

  constructor(private http: HttpClient) {}

  login(email: string, password: string): Observable<User> {
    return this.http.post<User>(`${API}/auth/login`, { email, password });
  }


settle(ref: string): Observable<Claim> {
  return this.http.post<Claim>(`${API}/claims/${ref}/settle`, {});
}


  register(fullName: string, email: string, password: string, role: string): Observable<User> {
    return this.http.post<User>(`${API}/auth/register`, {
      fullName, email, password, role
    });
  }

  claims(): Observable<Claim[]> {
    return this.http.get<Claim[]>(`${API}/claims`);
  }

  createClaim(body: object): Observable<Claim> {
    return this.http.post<Claim>(`${API}/claims`, body);
  }

  officers(): Observable<OfficerOption[]> {
    return this.http.get<OfficerOption[]>(`${API}/claims/officers`);
  }

  assign(ref: string, officerId: number): Observable<Claim> {
    return this.http.put<Claim>(`${API}/claims/${ref}/assign`, { officerId });
  }

  requestAdditionalInfo(ref: string, note: string): Observable<Claim> {
    return this.http.patch<Claim>(`${API}/claims/${ref}/status`, {
      status: 'ADDITIONAL_INFO_REQUIRED',
      note
    });
  }

  submitAdditionalInformation(ref: string, information: string): Observable<Claim> {
    return this.http.post<Claim>(
      `${API}/claims/${ref}/additional-information`,
      { information }
    );
  }

  decide(
    ref: string,
    decision: string,
    approvedAmount: number | null,
    reason: string
  ): Observable<Claim> {
    return this.http.post<Claim>(`${API}/claims/${ref}/decision`, {
      decision, approvedAmount, reason
    });
  }




  dashboard(): Observable<any> {
    return this.http.get(`${API}/dashboard`);
  }

  history(ref: string): Observable<any[]> {
    return this.http.get<any[]>(`${API}/claims/${ref}/history`);
  }
}
