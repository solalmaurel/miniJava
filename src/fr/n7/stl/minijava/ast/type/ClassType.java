package fr.n7.stl.minijava.ast.type;

import fr.n7.stl.minijava.ast.type.declaration.ClassDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.minic.ast.type.AtomicType;
import fr.n7.stl.util.Logger;
public class ClassType implements Type {
	
	protected String name;
	protected HierarchicalScope<Declaration> scope;


	public ClassType(String _name) {
		this.name = _name;
		this.scope = null;
	}

	public String getName() {
		return name;
	}

	@Override
	public boolean equalsTo(Type _other) {
		if (_other instanceof ClassType) {
			return this.name.equals(((ClassType) _other).name);
		}
		return false;
	}

	@Override
	public boolean compatibleWith(Type _other) {
		if (_other instanceof ClassType) {
			ClassType otherClass = (ClassType) _other;

			if (this.equalsTo(_other)) {
				return true;
			}

			// Si on n'a pas de scope, on ne peut pas vérifier l'héritage
			// mais on peut essayer avec le scope de l'autre classe
			HierarchicalScope<Declaration> workingScope = this.scope;
			if (workingScope == null) {
				workingScope = otherClass.scope;
			}
			
			if (workingScope == null) {
				return false;
			}
			
			// Vérifier si this hérite de otherClass
			// (i.e., remonter la hiérarchie de this pour voir si on trouve otherClass)
			String currentClassName = this.name;
			while (currentClassName != null) {
				if (workingScope.knows(currentClassName)) {
					Declaration decl = workingScope.get(currentClassName);
					if (decl instanceof ClassDeclaration) {
						ClassDeclaration currentClass = (ClassDeclaration) decl;
						// Si on trouve la classe cible, c'est compatible
						if (currentClass.getName().equals(otherClass.name)) {
							return true;
						}
						// Sinon, continuer avec l'ancêtre
						currentClassName = currentClass.getAncestor();
					} else {
						break;
					}
				} else {
					break;
				}
			}
		}
		return false;
	}

	@Override
	public Type merge(Type _other) {
		if (this.compatibleWith(_other)) {
			return this;
		}
		return AtomicType.ErrorType;
	}

	@Override
	public int length() {
		return 1;
	}

	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		this.scope = _scope;  // Décommenter cette ligne essentielle !
		if (_scope.knows(this.name)) {
			Declaration declaration = _scope.get(this.name);
			if (declaration instanceof ClassDeclaration) {
				declaration = (ClassDeclaration) declaration;
				return true;
			} else {
				Logger.error(this.name + " is not a class.");
				return false;
			}
		} else {
			Logger.error(this.name + " has not been found.");
			return false;
		}
	}
	
	public String toString() {
		return " " + this.name + " ";
	}

}