
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  ApiService,
  Claim,
  User,
  OfficerOption
} from './core/api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
<div class="shell">
  <header class="topbar">
    <div class="brand">
      <span class="brand-mark">C</span>
      <div><b>CHUBB</b><small>CLAIMS MANAGEMENT</small></div>
    </div>
    <div class="top-actions" *ngIf="user">
      <span class="user-name">{{user.fullName}} · {{user.role}}</span>
      <button class="btn ghost" (click)="logout()">Sign out</button>
    </div>
  </header>

  <main class="container" *ngIf="!user">
    <section class="welcome">
      <div class="eyebrow">CHUBB APAC ENGINEERING · DEMO</div>
      <h1>Claims, made<br><em>clearer.</em></h1>
      <p>A single place to submit, manage and track insurance claims.</p>
    </section>

    <section class="auth-card">
      <div class="tabs">
        <button [class.active]="authMode==='login'"
          (click)="authMode='login'">Sign in</button>
        <button [class.active]="authMode==='register'"
          (click)="authMode='register'">Create account</button>
      </div>

      <form (ngSubmit)="submitAuth()">
        <label *ngIf="authMode==='register'">
          Full name
          <input [(ngModel)]="fullName" name="fullName" required>
        </label>
        <label>Email address
          <input type="email" [(ngModel)]="email" name="email" required>
        </label>
        <label>Password
          <input type="password" [(ngModel)]="password"
            name="password" required minlength="8">
        </label>
        <button class="btn primary full" [disabled]="busy">
          {{busy?'Please wait…':(authMode==='login'?'Sign in':'Create account')}}
        </button>
      </form>

      <p class="error" *ngIf="error">{{error}}</p>

      <div class="demo">
        <b>Demo accounts</b>
        <span>Claimant: customer&#64;chubb.demo / Customer&#64;123</span>
        <span>Officer: officer&#64;chubb.demo / Officer&#64;123</span>
      </div>
    </section>
  </main>

  <main class="app-content" *ngIf="user">
    <div class="page-heading">
      <div>
        <div class="eyebrow">
          {{user.role==='CLAIMANT'?'CUSTOMER PORTAL':'OPERATIONS'}}
        </div>
        <h1>{{user.role==='CLAIMANT'?'Your claims':'Claims overview'}}</h1>
        <p>
          {{user.role==='CLAIMANT'
            ?'Submit a claim and follow its progress.'
            :'Review incoming claims and manage your team workload.'}}
        </p>
      </div>

      <button *ngIf="user.role==='CLAIMANT'" class="btn primary"
        (click)="showForm=!showForm">
        {{showForm?'Close form':'+ New claim'}}
      </button>
    </div>

    <div class="stats" *ngIf="user.role!=='CLAIMANT'">
      <div class="stat">
        <small>Total claims</small>
        <strong>{{metrics?.totalClaims??claims.length}}</strong>
      </div>
      <div class="stat">
        <small>Submitted</small>
        <strong>{{metrics?.submitted??count('SUBMITTED')}}</strong>
      </div>
      <div class="stat">
        <small>Under review</small>
        <strong>{{metrics?.underReview??count('UNDER_REVIEW')}}</strong>
      </div>
      <div class="stat exposure">
        <small>Outstanding exposure</small>
        <strong>{{metrics?.outstandingLiability|currency:'INR':'symbol':'1.0-0'}}</strong>
      </div>
    </div>

    <section class="form-card" *ngIf="showForm">
      <h2>Report an incident</h2>
      <form class="claim-form" (ngSubmit)="submitClaim()">
        <label>Claim type
          <select [(ngModel)]="newClaim.type" name="type">
            <option value="MOTOR">Motor</option>
            <option value="PROPERTY">Property</option>
          </select>
        </label>

        <label>Incident date
          <input type="date" [(ngModel)]="newClaim.incidentDate"
            name="incidentDate" required>
        </label>

        <label>Estimated amount (INR)
          <input type="number" min="1"
            [(ngModel)]="newClaim.estimatedAmount"
            name="amount" required>
        </label>

        <label class="wide">What happened?
          <textarea rows="4"
            [(ngModel)]="newClaim.incidentDescription"
            name="description" required minlength="10"></textarea>
        </label>

        <button class="btn primary" [disabled]="busy">Submit claim</button>
      </form>
    </section>

    <section class="table-card">
      <div class="table-title">
        <h2>{{user.role==='CLAIMANT'?'Claim history':'Claims queue'}}</h2>
        <span>{{claims.length}} records</span>
      </div>

      <div class="empty" *ngIf="!claims.length">
        No claims found.
        {{user.role==='CLAIMANT'
          ?'Select New claim to report an incident.'
          :'Newly submitted claims will appear here.'}}
      </div>

      <div class="table-wrap" *ngIf="claims.length">
        <table>
          <thead>
            <tr>
              <th>Reference</th>
              <th>Type</th>
              <th>Incident date</th>
              <th *ngIf="user.role!=='CLAIMANT'">Claimant</th>
              <th>Estimate</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let c of claims">
              <td><b>{{c.referenceNumber}}</b></td>
              <td>{{c.type}}</td>
              <td>{{c.incidentDate}}</td>
              <td *ngIf="user.role!=='CLAIMANT'">{{c.claimantName}}</td>
              <td>{{c.estimatedAmount|currency:'INR':'symbol':'1.0-0'}}</td>
              <td>
                <span class="status" [ngClass]="c.status.toLowerCase()">
                  {{pretty(c.status)}}
                </span>
              </td>
              <td>
                <button class="link-btn"
                  (click)="openClaim(c)">View</button>

                <button *ngIf="isStaff() && c.status==='UNDER_REVIEW'"
                  class="link-btn" (click)="openDecision(c)">
                  Assess
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section class="detail-card" *ngIf="selected">
      <div class="table-title">
        <h2>{{selected.referenceNumber}}</h2>
        <button class="link-btn" (click)="closeClaim()">Close</button>
      </div>

      <p><b>Claim type:</b> {{selected.type}}</p>
      <p><b>Incident date:</b> {{selected.incidentDate}}</p>
      <p><b>Estimated amount:</b>
        {{selected.estimatedAmount|currency:'INR':'symbol':'1.0-0'}}
      </p>
      <p><b>Current status:</b> {{pretty(selected.status)}}</p>
      <p><b>Incident description:</b> {{selected.incidentDescription}}</p>
      <p><b>Assigned officer:</b>
        {{selected.assignedOfficer||'Not assigned'}}
      </p>
      <p><b>Decision:</b> {{selected.decisionReason||'Pending'}}</p>

      <div *ngIf="selected.additionalInformation">
        <h3>Additional information submitted</h3>
        <p>{{selected.additionalInformation}}</p>
      </div>

      <!-- Officer assignment -->
      <div class="decision" *ngIf="isStaff() && canAssign(selected)">
        <h3>Assign claim to officer</h3>

        <label>Select officer
          <select [(ngModel)]="selectedOfficerId" name="officer">
            <option [ngValue]="null">Select an officer</option>
            <option *ngFor="let officer of officers"
              [ngValue]="officer.id">
              {{officer.fullName}} ({{officer.email}})
            </option>
          </select>
        </label>

        <button class="btn primary" [disabled]="busy || !selectedOfficerId"
          (click)="assignOfficer()">
          Assign officer
        </button>
      </div>

      <!-- Request additional information -->
      <div class="decision"
        *ngIf="isStaff() && selected.status==='UNDER_REVIEW'">
        <h3>Request additional information</h3>

        <label>Information required from claimant
          <textarea rows="3" [(ngModel)]="requestNote"
            name="requestNote"
            placeholder="Explain what information is required"></textarea>
        </label>

        <button class="btn primary" [disabled]="busy || !requestNote.trim()"
          (click)="requestInfo()">
          Request information
        </button>
      </div>

      <!-- Claimant submits additional information -->
      <div class="decision"
        *ngIf="user?.role==='CLAIMANT' &&
               selected.status==='ADDITIONAL_INFO_REQUIRED'">
        <h3>Additional information requested</h3>

        <label>Enter the requested information
          <textarea rows="4" [(ngModel)]="additionalInfoText"
            name="additionalInfoText"
            placeholder="Provide the requested details"></textarea>
        </label>

        <button class="btn primary"
          [disabled]="busy || !additionalInfoText.trim()"
          (click)="submitAdditionalInfo()">
          Submit additional information
        </button>
      </div>

<!-- Settle approved claim -->
<div class="decision"
  *ngIf="isStaff() && selected.status==='APPROVED'">

  <h3>Settlement</h3>

  <p>This claim has been approved and is ready for settlement.</p>

  <button class="btn primary"
    [disabled]="busy"
    (click)="settleClaim()">
    Mark as Settled
  </button>

</div>

      <!-- Assessment -->
      <div class="decision" *ngIf="decisionClaim">
        <h3>Assess claim</h3>

        <label>Decision
          <select [(ngModel)]="decision" name="decision">
            <option value="APPROVED">Approve</option>
            <option value="REJECTED">Reject</option>
          </select>
        </label>

        <label *ngIf="decision==='APPROVED'">
          Approved amount
          <input type="number" min="0.01"
            [(ngModel)]="approvedAmount" name="approvedAmount">
        </label>

        <label>Reason
          <textarea [(ngModel)]="reason" name="reason"
            placeholder="Enter decision reason"></textarea>
        </label>

        <button class="btn primary"
          [disabled]="busy || !reason.trim() ||
            (decision==='APPROVED' && (!approvedAmount || approvedAmount<=0))"
          (click)="submitDecision()">
          Save decision
        </button>
      </div>

      <h3>Claim timeline</h3>
      <div class="timeline" *ngFor="let h of timeline">
        <b>{{pretty(h.status)}}</b>
        <span>{{h.note}} · {{h.changedBy}}</span>
      </div>
    </section>

    <p class="error" *ngIf="error">{{error}}</p>
    <p class="success" *ngIf="notice">{{notice}}</p>
  </main>

  <footer>Chubb APAC · Claims Management Assessment Prototype</footer>
</div>
`
})
export class AppComponent implements OnInit {



  user: User | null = null;
  claims: Claim[] = [];
  officers: OfficerOption[] = [];
  metrics: any = null;
  timeline: any[] = [];

  selected: Claim | null = null;
  decisionClaim: Claim | null = null;

  decision = 'APPROVED';
  approvedAmount: number | null = null;
  reason = '';

  selectedOfficerId: number | null = null;
  requestNote = '';
  additionalInfoText = '';

  authMode = 'login';
  email = '';
  password = '';
  fullName = '';
  role = 'CLAIMANT';

  busy = false;
  error = '';
  notice = '';
  showForm = false;

  newClaim: any = {
    type: 'MOTOR',
    incidentDate: new Date().toISOString().slice(0, 10),
    estimatedAmount: null,
    incidentDescription: ''
  };

  constructor(private api: ApiService) {}

  ngOnInit() {
    const raw = localStorage.getItem('chubb_user');

    if (raw) {
      this.user = JSON.parse(raw);
      this.refresh();
    }
  }

  isStaff(): boolean {
    return this.user?.role === 'OFFICER' || this.user?.role === 'ADMIN';
  }

  canAssign(claim: Claim): boolean {
    return claim.status === 'SUBMITTED' ||
           claim.status === 'UNDER_REVIEW';
  }


settleClaim() {
  if (!this.selected || this.selected.status !== 'APPROVED') {
    return;
  }

  this.busy = true;
  this.error = '';

  this.api.settle(this.selected.referenceNumber).subscribe({
    next: updated => {
      this.busy = false;
      this.selected = updated;
      this.notice = 'Claim successfully marked as settled.';
      this.afterWorkflowUpdate(updated);
    },
    error: e => {
      this.busy = false;
      this.error = e.error?.message || 'Unable to settle claim';
    }
  });
}


  submitAuth() {
    this.busy = true;
    this.error = '';

    const call = this.authMode === 'login'
      ? this.api.login(this.email, this.password)
      : this.api.register(this.fullName, this.email, this.password, this.role);

    call.subscribe({
      next: u => {
        this.user = u;
        localStorage.setItem('chubb_token', u.token);
        localStorage.setItem('chubb_user', JSON.stringify(u));
        this.busy = false;
        this.refresh();
      },
      error: e => {
        this.error = e.error?.message || 'Unable to authenticate';
        this.busy = false;
      }
    });
  }

  logout() {
    localStorage.clear();
    this.user = null;
    this.claims = [];
    this.selected = null;
    this.decisionClaim = null;
    this.officers = [];
  }

  refresh() {
    this.api.claims().subscribe({
      next: x => {
        this.claims = x;

        if (this.selected) {
          const updated = x.find(
            c => c.referenceNumber === this.selected?.referenceNumber
          );

          if (updated) {
            this.selected = updated;
          }
        }
      },
      error: e => {
        this.error = e.error?.message || 'Could not load claims';
      }
    });

    if (this.isStaff()) {
      this.api.dashboard().subscribe({
        next: x => this.metrics = x,
        error: () => {}
      });

      this.api.officers().subscribe({
        next: x => this.officers = x,
        error: e => {
          this.error = e.error?.message || 'Could not load officers';
        }
      });
    }
  }

  submitClaim() {
    this.busy = true;
    this.error = '';

    this.api.createClaim(this.newClaim).subscribe({
      next: c => {
        this.notice = `Claim submitted successfully. Reference: ${c.referenceNumber}`;
        this.showForm = false;
        this.newClaim = {
          type: 'MOTOR',
          incidentDate: new Date().toISOString().slice(0, 10),
          estimatedAmount: null,
          incidentDescription: ''
        };
        this.busy = false;
        this.refresh();
      },
      error: e => {
        this.error = e.error?.message || 'Could not submit claim';
        this.busy = false;
      }
    });
  }

  count(status: string) {
    return this.claims.filter(c => c.status === status).length;
  }

  pretty(s: string) {
    return s.toLowerCase()
      .replaceAll('_', ' ')
      .replace(/\b\w/g, x => x.toUpperCase());
  }

  openClaim(c: Claim) {
    this.selected = c;
    this.decisionClaim = null;
    this.selectedOfficerId = null;
    this.requestNote = '';
    this.additionalInfoText = '';
    this.loadHistory(c);
  }

  closeClaim() {
    this.selected = null;
    this.decisionClaim = null;
    this.timeline = [];
  }

  loadHistory(c: Claim) {
    this.timeline = [];

    this.api.history(c.referenceNumber).subscribe({
      next: x => this.timeline = x,
      error: () => {}
    });
  }

  assignOfficer() {
    if (!this.selected || !this.selectedOfficerId) {
      return;
    }

    this.busy = true;
    this.error = '';

    this.api.assign(
      this.selected.referenceNumber,
      this.selectedOfficerId
    ).subscribe({
      next: updated => {
        this.busy = false;
        this.notice = 'Officer assigned successfully.';
        this.selected = updated;
        this.afterWorkflowUpdate(updated);
      },
      error: e => {
        this.busy = false;
        this.error = e.error?.message || 'Unable to assign officer';
      }
    });
  }

  requestInfo() {
    if (!this.selected || !this.requestNote.trim()) {
      return;
    }

    this.busy = true;
    this.error = '';

    this.api.requestAdditionalInfo(
      this.selected.referenceNumber,
      this.requestNote.trim()
    ).subscribe({
      next: updated => {
        this.busy = false;
        this.notice = 'Additional information requested from claimant.';
        this.requestNote = '';
        this.selected = updated;
        this.decisionClaim = null;
        this.afterWorkflowUpdate(updated);
      },
      error: e => {
        this.busy = false;
        this.error = e.error?.message || 'Unable to request information';
      }
    });
  }

  submitAdditionalInfo() {
    if (!this.selected || !this.additionalInfoText.trim()) {
      return;
    }

    this.busy = true;
    this.error = '';

    this.api.submitAdditionalInformation(
      this.selected.referenceNumber,
      this.additionalInfoText.trim()
    ).subscribe({
      next: updated => {
        this.busy = false;
        this.notice = 'Additional information submitted successfully.';
        this.additionalInfoText = '';
        this.selected = updated;
        this.afterWorkflowUpdate(updated);
      },
      error: e => {
        this.busy = false;
        this.error = e.error?.message ||
          'Unable to submit additional information';
      }
    });
  }

  openDecision(c: Claim) {
    this.selected = c;
    this.decisionClaim = c;
    this.decision = 'APPROVED';
    this.approvedAmount = c.estimatedAmount;
    this.reason = '';
    this.loadHistory(c);
  }

  submitDecision() {
    if (!this.decisionClaim) {
      return;
    }

    this.busy = true;
    this.error = '';

    this.api.decide(
      this.decisionClaim.referenceNumber,
      this.decision,
      this.decision === 'APPROVED' ? this.approvedAmount : null,
      this.reason.trim()
    ).subscribe({
      next: updated => {
        this.busy = false;
        this.notice = 'Claim decision saved.';
        this.selected = updated;
        this.decisionClaim = null;
        this.afterWorkflowUpdate(updated);
      },
      error: e => {
        this.busy = false;
        this.error = e.error?.message || 'Unable to save decision';
      }
    });
  }

  private afterWorkflowUpdate(updated: Claim) {
    this.refresh();
    this.loadHistory(updated);
  }
}
