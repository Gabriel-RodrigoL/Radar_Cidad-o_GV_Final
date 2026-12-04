
import { AfterViewInit, ChangeDetectorRef, Component, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin, Subscription } from 'rxjs';
import * as L from 'leaflet';
import { ApiService, Denuncia } from './api.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <main class="dashboard">
      <section class="panel-hero">
        <p class="eyebrow">Nossa cidade, em perspectiva</p>
        <h1>Transparência que aproxima.</h1>
        <p>Acompanhe os problemas reportados na Grande Vitória.</p>
        <a [href]="csvUrl">↓ Exportar resultados em CSV</a>
      </section>

      <section class="metrics" aria-label="Indicadores gerais">
        <article><span>Total de relatos</span><strong>{{summary.total}}</strong></article>
        <article><span>Recebidos</span><strong>{{summary.recebidas}}</strong></article>
        <article><span>Em análise</span><strong>{{summary.emAnalise}}</strong></article>
        <article><span>Resolvidos</span><strong>{{summary.resolvidas}}</strong></article>
      </section>

      <section class="filter-bar" aria-label="Filtros">
        <label>
          Categoria
          <select [(ngModel)]="categoria" (ngModelChange)="filter()">
            <option value="">Todas</option>
            <option *ngFor="let c of categorias" [value]="c">{{label(c)}}</option>
          </select>
        </label>

        <label>
          Prioridade
          <select [(ngModel)]="prioridade" (ngModelChange)="filter()">
            <option value="">Todas</option>
            <option *ngFor="let p of prioridades" [value]="p">{{label(p)}}</option>
          </select>
        </label>

        <label>
          Situação
          <select [(ngModel)]="situacao" (ngModelChange)="filter()">
            <option value="">Todas</option>
            <option value="RECEBIDA">Recebida</option>
            <option value="EM_ANALISE">Em análise</option>
            <option value="RESOLVIDA">Resolvida</option>
          </select>
        </label>

        <button (click)="load()" [disabled]="loading">↻ Atualizar</button>
      </section>

      <p role="status" aria-live="polite">
        {{loading ? 'Carregando ocorrências…' : total + ' ocorrências encontradas'}}
      </p>

      <p class="error" role="alert" *ngIf="error">{{error}}</p>

      <section class="panel-grid">
        <div class="panel-card map-panel">
          <h2>Onde precisamos agir</h2>
          <p class="privacy">Mapa dos relatos desta página.</p>
          <div id="dashboard-map" class="map" aria-label="Mapa de ocorrências"></div>
        </div>

        <div class="panel-card">
          <h2>Relatos recentes</h2>
          <p class="privacy">Anexos são preservados para a gestão.</p>

          <article class="item" *ngFor="let item of items">
            <div>
              <small>{{item.protocolo}} · {{item.criadaEm | date:'dd/MM/yyyy HH:mm'}}</small>
              <h3>{{label(item.categoriaSugerida)}}</h3>
              <p>{{item.descricao}}</p>
              <p>{{item.endereco || 'Local marcado no mapa'}}</p>
              <small>{{label(item.situacao)}}</small>
            </div>
            <span [class.critical]="item.prioridadeSugerida==='CRITICA'">
              {{label(item.prioridadeSugerida)}}
            </span>
          </article>

          <p *ngIf="!loading && !items.length && !error">
            Nenhum relato com esses filtros.
          </p>

          <nav class="pagination" aria-label="Paginação">
            <button (click)="changePage(-1)" [disabled]="page===0 || loading">Anterior</button>
            <span>{{page+1}} / {{pages || 1}}</span>
            <button (click)="changePage(1)" [disabled]="page+1>=pages || loading">Próxima</button>
          </nav>
        </div>
      </section>
    </main>
  `
})
export class PainelComponent implements AfterViewInit, OnDestroy {

  summary = {
    total: 0,
    recebidas: 0,
    emAnalise: 0,
    resolvidas: 0
  };

  items: Denuncia[] = [];

  categorias = [
    'BURACO_VIA',
    'ACESSIBILIDADE',
    'ILUMINACAO',
    'LIMPEZA_URBANA',
    'SEGURANCA',
    'OUTROS'
  ];

  prioridades = ['BAIXA', 'MEDIA', 'ALTA', 'CRITICA'];

  categoria = '';
  prioridade = '';
  situacao = '';

  total = 0;
  pages = 0;
  page = 0;
  loading = false;
  error = '';

  private map?: L.Map;
  private markers = L.layerGroup();
  private request?: Subscription;

  // Centro aproximado da Grande Vitória
  private readonly centroMapa: L.LatLngExpression = [-20.3155, -40.3128];

  constructor(
    private api: ApiService,
    private cdr: ChangeDetectorRef
  ) {}

  get filters() {
    return Object.fromEntries(
      Object.entries({
        categoria: this.categoria,
        prioridade: this.prioridade,
        situacao: this.situacao
      }).filter(([, value]) => value)
    );
  }

  get csvUrl() {
    return this.api.csvUrl(this.filters);
  }

  ngAfterViewInit() {
    this.map = L.map('dashboard-map').setView(this.centroMapa, 11);

    L.tileLayer(
      'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',
      {
        attribution: '© OpenStreetMap contributors',
        maxZoom: 19
      }
    ).addTo(this.map);

    this.markers.addTo(this.map);

    setTimeout(() => {
      this.map?.invalidateSize();
    }, 300);

    this.load();
  }

  filter() {
    this.page = 0;
    this.load();
  }

  changePage(delta: number) {
    this.page += delta;
    this.load();
  }

  load() {
    this.request?.unsubscribe();

    this.loading = true;
    this.error = '';

    this.request = forkJoin({
      summary: this.api.summary(),
      reports: this.api.list({
        ...this.filters,
        pagina: this.page,
        tamanho: 6
      })
    }).subscribe({
      next: ({ summary, reports }) => {

        this.summary = summary;
        this.items = reports.itens;
        this.total = reports.total;
        this.pages = reports.totalPaginas;

        this.markers.clearLayers();

        const validPoints: L.LatLng[] = [];

        for (const item of this.items) {

          const latitude = Number(item.latitude);
          const longitude = Number(item.longitude);

          // Ignora coordenadas vazias ou inválidas
          if (
            !Number.isFinite(latitude) ||
            !Number.isFinite(longitude) ||
            latitude < -90 ||
            latitude > 90 ||
            longitude < -180 ||
            longitude > 180 ||
            (latitude === 0 && longitude === 0)
          ) {
            continue;
          }

          const point = L.latLng(latitude, longitude);

          validPoints.push(point);

          const popup = document.createElement('div');
          popup.textContent =
            this.label(item.categoriaSugerida) +
            ' — ' +
            this.label(item.prioridadeSugerida);

          L.circleMarker(point, {
            radius: 9,
            color: item.prioridadeSugerida === 'CRITICA'
              ? '#c9352b'
              : '#1351b4',
            fillColor: item.prioridadeSugerida === 'CRITICA'
              ? '#c9352b'
              : '#1351b4',
            fillOpacity: 0.8,
            weight: 2
          })
          .bindPopup(popup)
          .addTo(this.markers);
        }

        // Enquadra os marcadores válidos no mapa
        if (validPoints.length > 0 && this.map) {
          this.map.fitBounds(
            L.latLngBounds(validPoints),
            {
              padding: [35, 35],
              maxZoom: 15
            }
          );
        } else {
          this.map?.setView(this.centroMapa, 11);
        }

        this.loading = false;
        this.cdr.detectChanges();

        setTimeout(() => {
          this.map?.invalidateSize();
        }, 100);
      },

      error: () => {
        this.error =
          'Não foi possível carregar o painel. Tente atualizar novamente.';

        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  label(value: string) {
    return (value || '')
      .replaceAll('_', ' ')
      .toLowerCase()
      .replace(/\b\w/g, letter => letter.toUpperCase());
  }

  ngOnDestroy() {
    this.request?.unsubscribe();
    this.map?.remove();
  }
}
