package fr.n7.stl.minijava.expression.allocation;

import java.util.Iterator;
import java.util.List;

import fr.n7.stl.minic.ast.expression.accessible.AccessibleExpression;
import fr.n7.stl.minic.ast.expression.assignable.AssignableExpression;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.minijava.ast.type.ClassType;
import fr.n7.stl.minijava.ast.type.declaration.ClassDeclaration;
import fr.n7.stl.minijava.ast.type.declaration.ClassElement;
import fr.n7.stl.minijava.ast.type.declaration.ConstructorDeclaration;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.TAMFactory;
import fr.n7.stl.util.Logger;

public class ObjectAllocation implements AccessibleExpression, AssignableExpression {
	
	protected String name;
	
	protected List<AccessibleExpression> arguments;

	public ObjectAllocation(String _name, List<AccessibleExpression> _arguments) {
		this.name = _name;
		this.arguments = _arguments;
	}

	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		boolean result = true;
		for (AccessibleExpression argument : arguments) {
			result = result && argument.collectAndPartialResolve(_scope);
		}
		return result;
	}

	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		boolean result = true;
		for (AccessibleExpression argument : arguments) {
			result = result && argument.completeResolve(_scope);
		}

		Declaration classDecl = _scope.get(this.name);
		if (!(classDecl instanceof ClassDeclaration)) {
			Logger.error("La classe " + this.name + " n'existe pas");
			return false;
		}

		ClassDeclaration classDef = (ClassDeclaration) classDecl;
		boolean constructorFound = false;

		for (ClassElement element : classDef.getElements()) {
			if (element instanceof ConstructorDeclaration) {
				ConstructorDeclaration constructor = (ConstructorDeclaration) element;
				if (constructor.getParameters().size() == this.arguments.size()) {
					boolean typesMatch = true;
					for (int i = 0; i < arguments.size(); i++) {
						Type paramType = constructor.getParameters().get(i).getType();
						Type argType = arguments.get(i).getType();
						if (!argType.compatibleWith(paramType)) {
							typesMatch = false;
							break;
						}
					}
					if (typesMatch) {
						constructorFound = true;
						break;
					}
				}
			}
		}

		if (!constructorFound) {
			Logger.error("Aucun constructeur trouvé pour la classe " + this.name + " avec les arguments fournis");
			return false;
		}

		return result;
	}

	@Override
	public Type getType() {
		ClassType classType = new ClassType(name);
		return classType;
	}

	@Override
	public Fragment getCode(TAMFactory _factory) {
		Fragment code = _factory.createFragment();
		
		for (AccessibleExpression argument : arguments) {
			code.append(argument.getCode(_factory));
		}
		
		code.add(_factory.createPush(1)); 
		
		code.add(_factory.createLoadL(1));
		code.add(_factory.createStoreI(1));
		
		return code;
	}
	
	@Override
	public String toString() {
		String image = "";
		image += "new " + this.name + "( ";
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
