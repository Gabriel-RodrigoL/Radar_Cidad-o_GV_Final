import { ChangeDetectorRef, Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';
interface Registro {id:number;protocolo:string;descricao:string;situacao:string;metodoClassificacao:string;}
@Component({standalone:true,imports:[CommonModule,FormsModule],template:`
<main class="dashboard"><section class="panel-hero"><p class="eyebrow">Gestão de ocorrências</p><h1>Área administrativa</h1><p>Acesso restrito à equipe responsável pelo atendimento.</p></section>
<form class="panel-card" *ngIf="!authorized" (ngSubmit)="login()"><label for="credential">Credencial de acesso</label><input id="credential" name="credential" type="password" [(ngModel)]="token" autocomplete="off" required><button class="submit" [disabled]="busy">Entrar</button></form>
<p role="alert" class="error" *ngIf="error">{{error}}</p><p role="status" *ngIf="message">{{message}}</p>
<section class="panel-card" *ngIf="authorized"><button (click)="logout()">Sair da gestão</button><h2>Ocorrências recebidas</h2><p *ngIf="!items.length">Nenhuma ocorrência cadastrada.</p><article class="item" *ngFor="let item of items"><div><b>{{item.protocolo}}</b><p>{{item.descricao}}</p><small>Classificação: {{item.metodoClassificacao}}</small><label [for]="'status-'+item.id">Situação</label><select [id]="'status-'+item.id" [(ngModel)]="item.situacao"><option value="RECEBIDA">Recebida</option><option value="EM_ANALISE">Em análise</option><option value="RESOLVIDA">Resolvida</option></select><button class="submit" (click)="save(item)" [disabled]="busy">Salvar situação</button></div></article><nav class="pagination"><button (click)="page=page-1;load()" [disabled]="!page||busy">Anterior</button><span>{{page+1}} / {{pages||1}}</span><button (click)="page=page+1;load()" [disabled]="page+1>=pages||busy">Próxima</button></nav></section></main>`})
export class AdminComponent {
  token='';authorized=false;busy=false;error='';message='';items:Registro[]=[];page=0;pages=0;
  constructor(private http:HttpClient,private cdr:ChangeDetectorRef){}
  private get options(){return {headers:new HttpHeaders({Authorization:'Bearer '+this.token})};}
  login(){this.page=0;this.load();}
  load(){this.busy=true;this.error='';this.http.get<{itens:Registro[];totalPaginas:number}>('http://localhost:8081/api/admin/denuncias?pagina='+this.page,this.options).subscribe({next:r=>{this.items=r.itens;this.pages=r.totalPaginas;this.authorized=true;this.busy=false;this.cdr.detectChanges();},error:e=>this.fail(e)});}
  save(item:Registro){this.busy=true;this.error='';this.message='';this.http.patch('http://localhost:8081/api/denuncias/'+item.id+'/situacao?situacao='+item.situacao,{},this.options).subscribe({next:()=>{this.message='Situação atualizada com sucesso.';this.load();},error:e=>{this.fail(e);if(this.authorized)this.load();}});}
  private fail(e:any){this.busy=false;this.error=e.status===503?'A gestão ainda não foi configurada no servidor.':e.status===401?'Credencial inválida. Entre novamente.':'Falha na comunicação. Tente novamente.';if(e.status===401)this.logout();this.cdr.detectChanges();}
  logout(){this.token='';this.authorized=false;this.items=[];this.message='';}
}
