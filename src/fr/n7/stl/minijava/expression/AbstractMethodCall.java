package fr.n7.stl.minijava.expression;

import java.util.Iterator;
import java.util.List;

import fr.n7.stl.minic.ast.expression.Expression;
import fr.n7.stl.minic.ast.expression.accessible.AccessibleExpression;
import fr.n7.stl.minic.ast.instruction.Instruction;
import fr.n7.stl.minic.ast.instruction.declaration.FunctionDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.minijava.ast.type.declaration.ClassDeclaration;
import fr.n7.stl.minijava.ast.type.declaration.MethodDeclaration;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;
import fr.n7.stl.minijava.ast.type.ClassType;
import fr.n7.stl.minijava.ast.type.declaration.ClassDeclaration;


public abstract class AbstractMethodCall <ObjectKind extends Expression> implements Expression {
	
	protected String name;
	
	protected MethodDeclaration declaration;
	
	protected ObjectKind target;
	
	protected List<AccessibleExpression> arguments;

	public AbstractMethodCall(ObjectKind _target, String _name, List<AccessibleExpression> _arguments) {
		this.target = _target;
		this.name = _name;
		this.arguments = _arguments;
	}
	
	public AbstractMethodCall(String _name, List<AccessibleExpression> _arguments) {
		this( null, _name, _arguments);
	}

	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		boolean result = true;
		for (AccessibleExpression e : arguments) {
			result = result && e.collectAndPartialResolve(_scope);
		}
		if (target != null) {
			result = result && target.collectAndPartialResolve(_scope);
		}
		return result;
	}

	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		boolean result = true;
		
		for (AccessibleExpression e : arguments) {
			result = result && e.completeResolve(_scope);
		}
		
		if (target != null) {
			result = result && target.completeResolve(_scope);
		}
		
		if (result) {
			if (target != null) {
				Type targetType = target.getType();
				if (targetType instanceof ClassType) {
					ClassType classType = (ClassType) targetType;
					String className = classType.getName();
					
					if (_scope.knows(className)) {
						Declaration classDecl = _scope.get(className);
						if (classDecl instanceof ClassDeclaration) {
							ClassDeclaration clazz = (ClassDeclaration) classDecl;

							this.declaration = clazz.getMethod(this.name);
							if (this.declaration == null) {
								return false; 
							}
						} else {
							return false; 
						}
					} else {
						return false; // On a pas trouvé la classe
					}
				} else {
					return false; 
				}
			} else {

				if (_scope.knows(this.name)) {
					Declaration methodDecl = _scope.get(this.name);
					if (methodDecl instanceof MethodDeclaration) {
						this.declaration = (MethodDeclaration) methodDecl;
					} else {
						return false; 
					}
				} else {
					return false; 
				}
			}
		}
		
		return result;
	}

	@Override
	public Type getType() {
		if (this.declaration != null) {
			return this.declaration.getType();
		}
		return null;
	}
	
	@Override
	public String toString() {
		String image = "";
		if (this.target != null) {
			image += this.target + ".";
		}
		image += this.name +"( ";
		Iterator<AccessibleExpression> iterator = this.arguments.iterator();
		if (iterator.hasNext()) {
			AccessibleExpression argument = iterator.next();
			image += argument;
			while (iterator.hasNext()) {
				 argument = iterator.next();
				 image += " ," + argument;
			}
		}
		image += ")";
		return image;
	}

}
