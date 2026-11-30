import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { BibliotecaFacade } from './services/biblioteca.facade';
import { LibroListaComponent } from './components/libro-lista.component';
import { Libro } from './models/libro';
@Component({selector:'app-root',standalone:true,imports:[ReactiveFormsModule,LibroListaComponent],templateUrl:'./app.component.html'})
export class AppComponent implements OnInit {
 readonly vm=inject(BibliotecaFacade);private readonly fb=inject(FormBuilder);
 readonly anioActual=new Date().getFullYear(); editando:number|null=null; pendiente:Libro|null=null;
 readonly form=this.fb.nonNullable.group({titulo:['',[Validators.required,Validators.maxLength(200),Validators.pattern(/\S/)]],autor:['',[Validators.required,Validators.maxLength(120),Validators.pattern(/\S/)]],anioPublicacion:[this.anioActual,[Validators.required,Validators.min(1),Validators.max(this.anioActual),Validators.pattern(/^\d+$/)]],genero:['',[Validators.required,Validators.maxLength(80),Validators.pattern(/\S/)]]});
 readonly busqueda=this.fb.nonNullable.control('',[Validators.required,Validators.pattern(/^[1-9]\d*$/)]);
 ngOnInit():void{this.vm.cargar();}
 buscar():void{if(this.busqueda.invalid){this.busqueda.markAsTouched();return;}this.vm.buscar(Number(this.busqueda.value));}
 editar(id:number):void{this.vm.buscar(id,libro=>{this.editando=libro.id;this.form.patchValue(libro);document.getElementById('titulo')?.focus();});}
 guardar():void{if(this.form.invalid){this.form.markAllAsTouched();return;}const v=this.form.getRawValue();this.vm.guardar(this.editando,{...v,titulo:v.titulo.trim(),autor:v.autor.trim(),genero:v.genero.trim()},()=>this.limpiar());}
 limpiar():void{this.editando=null;this.form.reset({titulo:'',autor:'',anioPublicacion:this.anioActual,genero:''});}
 confirmarEliminar():void{if(this.pendiente){const id=this.pendiente.id;this.vm.eliminar(id);if(this.editando===id)this.limpiar();this.pendiente=null;}}
}
