import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { MediationConfiguration, MediationService } from '../services/mediation.service';

@Component({
  selector: 'app-mediation-config',
  template: `
<div class="column-hold">
  <div class="column">
    <div class="table-box">
      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Order</th>
            <th>Plugin</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let config of configurations; trackBy: trackByConfigId">
            <td>
              <a class="cell" (click)="selectConfiguration(config)">
                {{ config.name }}
              </a>
            </td>
            <td>
              <a class="cell" (click)="selectConfiguration(config)">
                {{ config.orderValue }}
              </a>
            </td>
            <td>
              <a class="cell" (click)="selectConfiguration(config)">
                {{ config.pluginDescription || 'Plugin' }}
              </a>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div class="btn-box">
      <button class="submit" (click)="createConfiguration()">Create</button>
      <button class="submit" (click)="backToList()">Back</button>
    </div>
  </div>
  <div class="column">
    <div *ngIf="loading" class="loading">Loading...</div>
    <div *ngIf="error" class="msg-box error">{{ error }}</div>
  </div>
</div>
  `,
  styleUrls: ['./mediation-config.component.css']
})
export class MediationConfigComponent implements OnInit {
  configurations: MediationConfiguration[] = [];
  selectedConfig: MediationConfiguration | null = null;
  loading = false;
  error: string | null = null;
  showEditForm = false;
  editingConfig: MediationConfiguration | null = null;

  constructor(
    private mediationService: MediationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadConfigurations();
  }

  loadConfigurations(): void {
    this.loading = true;
    this.error = null;
    this.mediationService.getAllConfigurations().subscribe({
      next: (data) => {
        this.configurations = data || [];
        this.loading = false;
      },
      error: (err) => {
        this.error = `Failed to load configurations: ${err.message}`;
        this.loading = false;
      }
    });
  }

  selectConfiguration(config: MediationConfiguration): void {
    this.selectedConfig = config;
    this.showEditForm = false;
  }

  isConfigSelected(config: MediationConfiguration): boolean {
    return this.selectedConfig?.id === config.id;
  }

  trackByConfigId(index: number, config: MediationConfiguration): number {
    return config.id!;
  }

  createConfiguration(): void {
    this.editingConfig = {
      id: 0,
      name: '',
      orderValue: 1,
      pluggableTaskId: 0,
      entityId: 0,
      createDatetime: new Date().toISOString(),
      versionNum: 0
    };
    this.showEditForm = true;
    this.selectedConfig = null;
  }

  editConfiguration(config: MediationConfiguration): void {
    this.editingConfig = { ...config };
    this.showEditForm = true;
    this.selectedConfig = null;
  }

  saveConfiguration(): void {
    if (!this.editingConfig) return;

    const isNew = !this.editingConfig.id || this.editingConfig.id === 0;
    
    if (isNew) {
      this.mediationService.createConfiguration(this.editingConfig).subscribe({
        next: () => {
          this.loadConfigurations();
          this.cancelEdit();
        },
        error: (err) => {
          this.error = `Failed to create configuration: ${err.message}`;
        }
      });
    } else {
      this.mediationService.updateConfiguration(this.editingConfig).subscribe({
        next: () => {
          this.loadConfigurations();
          this.cancelEdit();
        },
        error: (err) => {
          this.error = `Failed to update configuration: ${err.message}`;
        }
      });
    }
  }

  deleteConfiguration(config: MediationConfiguration): void {
    if (confirm(`Are you sure you want to delete configuration "${config.name}"?`)) {
      this.mediationService.deleteConfiguration(config.id!).subscribe({
        next: () => {
          this.loadConfigurations();
          if (this.selectedConfig?.id === config.id) {
            this.selectedConfig = null;
          }
        },
        error: (err) => {
          this.error = `Failed to delete configuration: ${err.message}`;
        }
      });
    }
  }

  triggerMediation(config: MediationConfiguration): void {
    this.mediationService.triggerMediation(config.id!).subscribe({
      next: (processId) => {
        alert(`Mediation triggered successfully. Process ID: ${processId}`);
        this.router.navigate(['/mediation']);
      },
      error: (err) => {
        this.error = `Failed to trigger mediation: ${err.message}`;
      }
    });
  }

  cancelEdit(): void {
    this.showEditForm = false;
    this.editingConfig = null;
  }

  backToList(): void {
    this.router.navigate(['/mediation']);
  }
}