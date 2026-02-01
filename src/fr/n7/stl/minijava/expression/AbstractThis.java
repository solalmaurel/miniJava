package fr.n7.stl.minijava.expression;

import fr.n7.stl.minic.ast.expression.Expression;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.minijava.ast.type.ClassType;
import fr.n7.stl.minijava.ast.type.declaration.ClassDeclaration;

public abstract class AbstractThis <ObjectKind extends Expression> implements Expression {

	protected ClassType currentClassType;

	public AbstractThis() {
		this.currentClassType = null;
	}

	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		return true;
	}

	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {

		if (this.currentClassType == null) {


			this.currentClassType = new ClassType("CurrentClass"); 
		}
		return true;
	}

	@Override
	public Type getType() {
		return this.currentClassType;
	}
	
	@Override
	public String toString() {
		return "this";
	}
}
