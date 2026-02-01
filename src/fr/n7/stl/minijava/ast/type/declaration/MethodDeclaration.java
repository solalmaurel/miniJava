package fr.n7.stl.minijava.ast.type.declaration;

import java.util.Iterator;
import java.util.List;

import fr.n7.stl.minic.ast.Block;
import fr.n7.stl.minic.ast.instruction.Instruction;
import fr.n7.stl.minic.ast.instruction.declaration.FunctionDeclaration;
import fr.n7.stl.minic.ast.instruction.declaration.ParameterDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;

public class MethodDeclaration extends ClassElement implements Instruction {
	
	protected boolean concrete;
	
	protected List<ParameterDeclaration> parameters;
	
	protected Block body;
	
	protected Type type;
	
	protected String className; // Nom de la classe contenante
	
	public MethodDeclaration(String _name, Type _type, List<ParameterDeclaration> _parameters, Block _body) {
		super( _name );
		this.parameters = _parameters;
		this.body = _body;
		this.concrete = (_body != null);
		this.type = _type;
		this.className = null; // Sera défini par la ClassDeclaration
	}
	
	public MethodDeclaration(String _name, Type _type, List<ParameterDeclaration> _parameters) {
		this( _name, _type, _parameters, null);
	}

	/**
	 * Définit le nom de la classe contenante
	 */
	public void setClassName(String className) {
		this.className = className;
	}

	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		if (this.body != null) {
			return this.body.collectAndPartialResolve(_scope);
		}
		return true;
	}

	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope, FunctionDeclaration _container) {
		return this.collectAndPartialResolve(_scope);
	}

	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		if (this.body != null) {
			return this.body.completeResolve(_scope);
		}
		return true;
	}

	@Override
	public boolean checkType() {
		if (this.body != null) {
			return this.body.checkType();
		}
		return true;
	}

	@Override
	public int allocateMemory(Register _register, int _offset) {
		if (this.body != null) {
			this.body.allocateMemory(_register, _offset);
		}
		return 0;
	}

	@Override
	public Fragment getCode(TAMFactory _factory) {
		Fragment code = _factory.createFragment();
		
		// Générer le code du corps de la méthode
		if (this.body != null) {
			code.append(this.body.getCode(_factory));
		}
		
		// Retour de méthode 
		// Les méthodes d'instance reçoivent l'objet "this" comme paramètre (1 mot)
		// et ne retournent rien pour l'instant (0 mots)
		code.add(_factory.createReturn(0, 1));
		
		// Ajouter l'étiquette de la méthode au début avec le nom de la classe
		String methodLabel = "method_" + this.getClassName() + "_" + this.name;
		code.addPrefix(methodLabel);
		
		return code;
	}
	
	/**
	 * Récupère le nom de la classe contenante
	 */
	private String getClassName() {
		return this.className != null ? this.className : "UnknownClass";
	}
	
	@Override
	public String toString() {
		String image = "";
		if (! this.concrete) {
			image += "abstract ";
		}
		image += this.accessRight + " " + this.type + " " + this.name + "( ";
		Iterator<ParameterDeclaration> iterator = this.parameters.iterator();
		if (iterator.hasNext()) {
			ParameterDeclaration parameter = iterator.next();
			image += parameter;
			while (iterator.hasNext()) {
				 parameter = iterator.next();
				 image += " ," + parameter;
			}
		}
		image += ")";
		if (this.concrete) {
			image += this.body; 
		} else {
			image += ";";
		}
		return image;
	}

	@Override
	public Type getType() {
		return this.type;
	}

	public List<ParameterDeclaration> getParameters() {
		return this.parameters;
	}

}
